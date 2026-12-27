
package com.example.minisocialfirebase;

import android.content.Intent;
import android.content.SharedPreferences;
import android.net.Uri;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.SetOptions;

import java.util.HashMap;
import java.util.Map;

public class ProfileFragment extends Fragment {

    private ImageView profileImage;
    private EditText profileName, profileBio;

    private Button chooseImageButton;
    private Button saveProfileButton;
    private Button logoutButton;

    private FirebaseAuth auth;
    private FirebaseFirestore firestore;

    private String userId;

    private Uri selectedImageUri;

    private SharedPreferences preferences;

    private ActivityResultLauncher<String[]> imagePicker;

    public ProfileFragment() {
    }

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        imagePicker = registerForActivityResult(
                new ActivityResultContracts.OpenDocument(),
                uri -> {
                    if (uri != null && isAdded()) {

                        selectedImageUri = uri;

                        try {
                            requireContext()
                                    .getContentResolver()
                                    .takePersistableUriPermission(
                                            uri,
                                            Intent.FLAG_GRANT_READ_URI_PERMISSION
                                    );
                        } catch (Exception e) {
                            // Continue displaying the selected image.
                        }

                        profileImage.setImageURI(uri);
                    }
                }
        );
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {

        View view = inflater.inflate(
                R.layout.fragment_profile,
                container,
                false
        );

        profileImage = view.findViewById(R.id.profileImage);
        profileName = view.findViewById(R.id.profileName);
        profileBio = view.findViewById(R.id.profileBio);

        chooseImageButton = view.findViewById(R.id.chooseImageButton);
        saveProfileButton = view.findViewById(R.id.saveProfileButton);
        logoutButton = view.findViewById(R.id.logoutButton);

        auth = FirebaseAuth.getInstance();
        firestore = FirebaseFirestore.getInstance();

        FirebaseUser user = auth.getCurrentUser();

        if (user == null) {
            return view;
        }

        userId = user.getUid();

        preferences = requireContext().getSharedPreferences(
                "ProfileImages",
                android.content.Context.MODE_PRIVATE
        );

        loadLocalImage();
        loadProfile();

        chooseImageButton.setOnClickListener(v ->
                imagePicker.launch(new String[]{"image/*"})
        );

        saveProfileButton.setOnClickListener(v ->
                saveProfile()
        );

        logoutButton.setOnClickListener(v ->
                logout()
        );

        return view;
    }

    private void loadLocalImage() {

        String savedUri = preferences.getString(
                userId + "_photo",
                ""
        );

        if (!savedUri.isEmpty()) {
            try {
                Uri uri = Uri.parse(savedUri);
                profileImage.setImageURI(uri);
            } catch (Exception e) {
                profileImage.setImageResource(
                        android.R.drawable.ic_menu_camera
                );
            }
        }
    }

    private void loadProfile() {

        firestore.collection("users")
                .document(userId)
                .get()
                .addOnSuccessListener(document -> {

                    if (!isAdded()) return;

                    if (document.exists()) {

                        String name = document.getString("name");
                        String bio = document.getString("bio");

                        if (name != null) {
                            profileName.setText(name);
                        }

                        if (bio != null) {
                            profileBio.setText(bio);
                        }
                    }
                })
                .addOnFailureListener(e -> {

                    if (!isAdded()) return;

                    Toast.makeText(
                            requireContext(),
                            "Could not load profile: " + e.getMessage(),
                            Toast.LENGTH_LONG
                    ).show();
                });
    }

    private void saveProfile() {

        String name = profileName.getText().toString().trim();
        String bio = profileBio.getText().toString().trim();

        if (name.isEmpty()) {
            profileName.setError("Please enter your name");
            return;
        }

        saveProfileButton.setEnabled(false);
        saveProfileButton.setText("SAVING...");

        Map<String, Object> profile = new HashMap<>();

        profile.put("uid", userId);
        profile.put("name", name);
        profile.put("bio", bio);

        firestore.collection("users")
                .document(userId)
                .set(profile, SetOptions.merge())
                .addOnSuccessListener(unused -> {

                    if (!isAdded()) return;

                    if (selectedImageUri != null) {

                        preferences.edit()
                                .putString(
                                        userId + "_photo",
                                        selectedImageUri.toString()
                                )
                                .apply();
                    }

                    saveProfileButton.setEnabled(true);
                    saveProfileButton.setText("SAVE PROFILE");

                    selectedImageUri = null;

                    Toast.makeText(
                            requireContext(),
                            "Profile saved successfully!",
                            Toast.LENGTH_SHORT
                    ).show();
                })
                .addOnFailureListener(e -> {

                    if (!isAdded()) return;

                    saveProfileButton.setEnabled(true);
                    saveProfileButton.setText("SAVE PROFILE");

                    Toast.makeText(
                            requireContext(),
                            "Save failed: " + e.getMessage(),
                            Toast.LENGTH_LONG
                    ).show();
                });
    }

    private void logout() {

        auth.signOut();

        Intent intent = new Intent(
                requireActivity(),
                LoginActivity.class
        );

        intent.setFlags(
                Intent.FLAG_ACTIVITY_NEW_TASK |
                        Intent.FLAG_ACTIVITY_CLEAR_TASK
        );

        startActivity(intent);
        requireActivity().finish();
    }
}
