
package com.example.minisocialfirebase;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.ArrayList;
import java.util.List;

public class ChatFragment extends Fragment {

    private EditText messageInput;
    private Button sendButton;
    private RecyclerView messagesRecyclerView;

    private ChatAdapter adapter;
    private List<ChatMessage> messageList;

    private DatabaseReference messagesRef;
    private ValueEventListener messagesListener;

    private String currentUserId;
    private String currentUserName = "User";

    public ChatFragment() {
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {

        View view = inflater.inflate(
                R.layout.fragment_chat, container, false);

        messageInput = view.findViewById(R.id.messageInput);
        sendButton = view.findViewById(R.id.sendButton);
        messagesRecyclerView =
                view.findViewById(R.id.messagesRecyclerView);

        FirebaseUser user =
                FirebaseAuth.getInstance().getCurrentUser();

        if (user == null) {
            Toast.makeText(requireContext(),
                    "Please login first",
                    Toast.LENGTH_SHORT).show();
            return view;
        }

        currentUserId = user.getUid();

        messagesRef = FirebaseDatabase
                .getInstance("https://minisocialfirebase-default-rtdb.europe-west1.firebasedatabase.app/")
                .getReference("messages");

        messageList = new ArrayList<>();
        adapter = new ChatAdapter(messageList);

        messagesRecyclerView.setLayoutManager(
                new LinearLayoutManager(requireContext()));

        messagesRecyclerView.setAdapter(adapter);

        sendButton.setOnClickListener(v -> sendMessage());

        loadUserName();
        loadMessages();

        return view;
    }

    private void loadUserName() {

        FirebaseFirestore.getInstance()
                .collection("users")
                .document(currentUserId)
                .get()
                .addOnSuccessListener(document -> {

                    if (!isAdded()) return;

                    String name = document.getString("name");

                    if (name != null && !name.isEmpty()) {
                        currentUserName = name;
                    }
                });
    }

    private void sendMessage() {

        String text = messageInput.getText().toString().trim();

        if (text.isEmpty()) {
            Toast.makeText(requireContext(),
                    "Write a message first",
                    Toast.LENGTH_SHORT).show();
            return;
        }

        sendButton.setEnabled(false);
        sendButton.setText("SENDING...");

        ChatMessage message = new ChatMessage(
                currentUserId,
                currentUserName,
                text,
                System.currentTimeMillis()
        );

        messagesRef.push().setValue(message)
                .addOnSuccessListener(unused -> {

                    if (!isAdded()) return;

                    messageInput.setText("");
                    sendButton.setEnabled(true);
                    sendButton.setText("SEND");

                    Toast.makeText(requireContext(),
                            "Message sent successfully!",
                            Toast.LENGTH_SHORT).show();
                })
                .addOnFailureListener(e -> {

                    if (!isAdded()) return;

                    sendButton.setEnabled(true);
                    sendButton.setText("SEND");

                    Toast.makeText(requireContext(),
                            "Failed: " + e.getMessage(),
                            Toast.LENGTH_LONG).show();
                });
    }

    private void loadMessages() {

        messagesListener = new ValueEventListener() {

            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {

                if (!isAdded()) return;

                messageList.clear();

                for (DataSnapshot item : snapshot.getChildren()) {

                    ChatMessage message =
                            item.getValue(ChatMessage.class);

                    if (message != null) {
                        messageList.add(message);
                    }
                }

                adapter.notifyDataSetChanged();

                if (!messageList.isEmpty()) {
                    messagesRecyclerView.scrollToPosition(
                            messageList.size() - 1);
                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {

                if (!isAdded()) return;

                Toast.makeText(requireContext(),
                        "Loading error: " + error.getMessage(),
                        Toast.LENGTH_LONG).show();
            }
        };

        messagesRef.orderByChild("timestamp")
                .addValueEventListener(messagesListener);
    }

    @Override
    public void onDestroyView() {

        if (messagesRef != null && messagesListener != null) {
            messagesRef.orderByChild("timestamp")
                    .removeEventListener(messagesListener);
        }

        super.onDestroyView();
    }
}




