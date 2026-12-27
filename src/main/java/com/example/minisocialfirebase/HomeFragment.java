package com.example.minisocialfirebase;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.Query;

import java.util.ArrayList;
import java.util.List;

public class HomeFragment extends Fragment {

    private RecyclerView postsRecyclerView;
    private PostAdapter adapter;
    private List<Post> postList;

    public HomeFragment() {
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {

        View view = inflater.inflate(
                R.layout.fragment_home, container, false);

        postsRecyclerView =
                view.findViewById(R.id.postsRecyclerView);

        postsRecyclerView.setLayoutManager(
                new LinearLayoutManager(requireContext()));

        postList = new ArrayList<>();
        adapter = new PostAdapter(postList);
        postsRecyclerView.setAdapter(adapter);

        FirebaseFirestore.getInstance()
                .collection("posts")
                .orderBy("timestamp", Query.Direction.DESCENDING)
                .addSnapshotListener((snapshots, error) -> {

                    if (!isAdded()) return;

                    if (error != null) {
                        Toast.makeText(requireContext(),
                                error.getMessage(),
                                Toast.LENGTH_LONG).show();
                        return;
                    }

                    if (snapshots == null) return;

                    postList.clear();

                    for (com.google.firebase.firestore.DocumentSnapshot doc
                            : snapshots.getDocuments()) {

                        String name = doc.getString("authorName");
                        String content = doc.getString("content");

                        postList.add(new Post(
                                name == null ? "Unknown User" : name,
                                content == null ? "" : content
                        ));
                    }

                    adapter.notifyDataSetChanged();
                });

        return view;
    }
}




