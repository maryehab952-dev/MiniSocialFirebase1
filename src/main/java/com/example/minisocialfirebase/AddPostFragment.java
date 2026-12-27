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

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.HashMap;
import java.util.Map;

public class AddPostFragment extends Fragment {

    private EditText postInput;
    private Button publishButton;

    public AddPostFragment() {
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {

        View view = inflater.inflate(R.layout.fragment_add_post,
                container, false);

        postInput = view.findViewById(R.id.postInput);
        publishButton = view.findViewById(R.id.publishButton);

        publishButton.setOnClickListener(v -> publishPost());

        return view;
    }

    private void publishPost() {

        String content = postInput.getText().toString().trim();

        if (content.isEmpty()) {
            Toast.makeText(requireContext(),
                    "Please write something first",
                    Toast.LENGTH_SHORT).show();
            return;
        }

        FirebaseUser user =
                FirebaseAuth.getInstance().getCurrentUser();

        if (user == null) return;

        publishButton.setEnabled(false);
        publishButton.setText("PLEASE WAIT...");

        FirebaseFirestore db = FirebaseFirestore.getInstance();

        db.collection("users").document(user.getUid()).get()
                .addOnSuccessListener(document -> {

                    String name = document.getString("name");

                    if (name == null) {
                        name = user.getEmail();
                    }

                    Map<String, Object> post = new HashMap<>();
                    post.put("authorId", user.getUid());
                    post.put("authorName", name);
                    post.put("content", content);
                    post.put("timestamp",
                            com.google.firebase.firestore.FieldValue.serverTimestamp());

                    db.collection("posts").add(post)
                            .addOnSuccessListener(reference -> {
                                if (!isAdded()) return;

                                postInput.setText("");
                                publishButton.setEnabled(true);
                                publishButton.setText("PUBLISH POST");

                                Toast.makeText(requireContext(),
                                        "Post published successfully!",
                                        Toast.LENGTH_SHORT).show();
                            })
                            .addOnFailureListener(e -> showError(e));
                })
                .addOnFailureListener(e -> showError(e));
    }

    private void showError(Exception e) {
        if (!isAdded()) return;

        publishButton.setEnabled(true);
        publishButton.setText("PUBLISH POST");

        Toast.makeText(requireContext(),
                "Error: " + e.getMessage(),
                Toast.LENGTH_LONG).show();
    }
}
