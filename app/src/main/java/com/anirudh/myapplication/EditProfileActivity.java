package com.anirudh.myapplication;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.HashMap;
import java.util.Map;

public class EditProfileActivity extends AppCompatActivity {

    private EditText editTextName, editTextUsername;
    private Button buttonSaveProfile, buttonLogout;
    private TextView buttonBack, profileAvatar;

    private FirebaseAuth auth;
    private FirebaseFirestore db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_edit_profile);

        auth = FirebaseAuth.getInstance();
        db = FirebaseFirestore.getInstance();

        editTextName = findViewById(R.id.editTextName);
        editTextUsername = findViewById(R.id.editTextUsername);
        buttonSaveProfile = findViewById(R.id.buttonSaveProfile);
        buttonLogout = findViewById(R.id.buttonLogout);
        buttonBack = findViewById(R.id.buttonBack);
        profileAvatar = findViewById(R.id.profileAvatar);

        // Back button
        buttonBack.setOnClickListener(v -> finish());

        // Check authentication
        if (auth.getCurrentUser() == null) {
            openWelcomeScreen();
            return;
        }

        String uid = auth.getCurrentUser().getUid();

        // Load existing profile
        db.collection("users").document(uid).get()
                .addOnSuccessListener(document -> {
                    if (document.exists()) {
                        String name = document.getString("fullName");
                        String username = document.getString("username");

                        editTextName.setText(name);
                        editTextUsername.setText(username);

                        // Display the first letter of the name
                        if (name != null && !name.trim().isEmpty()) {
                            profileAvatar.setText(
                                    name.trim()
                                            .substring(0, 1)
                                            .toUpperCase()
                            );
                        }
                    }
                })
                .addOnFailureListener(e ->
                        Toast.makeText(
                                EditProfileActivity.this,
                                "Could not load profile: " + e.getMessage(),
                                Toast.LENGTH_LONG
                        ).show()
                );

        // Save profile changes
        buttonSaveProfile.setOnClickListener(v -> {

            String name = editTextName.getText()
                    .toString().trim();

            String username = editTextUsername.getText()
                    .toString().trim();

            if (name.isEmpty()) {
                editTextName.setError("Enter your full name");
                editTextName.requestFocus();
                return;
            }

            if (!username.matches("[a-zA-Z0-9_]{3,20}")) {
                editTextUsername.setError(
                        "Use 3-20 letters, numbers or underscores"
                );
                editTextUsername.requestFocus();
                return;
            }

            Map<String, Object> updates = new HashMap<>();
            updates.put("fullName", name);
            updates.put("username", username);

            buttonSaveProfile.setEnabled(false);

            db.collection("users").document(uid)
                    .update(updates)
                    .addOnSuccessListener(unused -> {
                        Toast.makeText(
                                EditProfileActivity.this,
                                "Profile updated successfully!",
                                Toast.LENGTH_SHORT
                        ).show();
                        finish();
                    })
                    .addOnFailureListener(e -> {
                        buttonSaveProfile.setEnabled(true);

                        Toast.makeText(
                                EditProfileActivity.this,
                                "Update failed: " + e.getMessage(),
                                Toast.LENGTH_LONG
                        ).show();
                    });
        });

        // Log Out
        buttonLogout.setOnClickListener(v -> {
            auth.signOut();
            openWelcomeScreen();
        });
    }

    private void openWelcomeScreen() {
        Intent intent = new Intent(
                EditProfileActivity.this,
                WelcomeActivity.class
        );

        intent.setFlags(
                Intent.FLAG_ACTIVITY_NEW_TASK
                        | Intent.FLAG_ACTIVITY_CLEAR_TASK
        );

        startActivity(intent);
        finish();
    }
}
