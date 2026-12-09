package com.anirudh.myapplication;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.HashMap;
import java.util.Map;

public class CreateProfileActivity extends AppCompatActivity {

    private EditText editTextName;
    private EditText editTextUsername;
    private Button buttonCreateProfile;

    private FirebaseAuth auth;
    private FirebaseFirestore db;

    private String email;
    private String password;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_create_profile);

        // Get signup details from the previous screen
        email = getIntent().getStringExtra("email");
        password = getIntent().getStringExtra("password");

        // Initialize Firebase
        auth = FirebaseAuth.getInstance();
        db = FirebaseFirestore.getInstance();

        // Connect XML views
        editTextName = findViewById(R.id.editTextName);
        editTextUsername = findViewById(R.id.editTextUsername);
        buttonCreateProfile = findViewById(R.id.buttonCreateProfile);

        buttonCreateProfile.setOnClickListener(v -> {

            String name = editTextName.getText().toString().trim();
            String username = editTextUsername.getText().toString().trim();

            // Check signup details
            if (email == null || password == null) {
                Toast.makeText(this,
                        "Signup details are missing. Please start again.",
                        Toast.LENGTH_LONG).show();
                return;
            }

            // Validate name
            if (name.isEmpty()) {
                editTextName.setError("Enter your full name");
                editTextName.requestFocus();
                return;
            }

            // Validate username
            if (username.isEmpty()) {
                editTextUsername.setError("Choose a username");
                editTextUsername.requestFocus();
                return;
            }

            if (!username.matches("[a-zA-Z0-9_]{3,20}")) {
                editTextUsername.setError(
                        "Use 3-20 letters, numbers or underscores");
                editTextUsername.requestFocus();
                return;
            }

            buttonCreateProfile.setEnabled(false);

            Toast.makeText(this,
                    "Creating your account...",
                    Toast.LENGTH_SHORT).show();

            // Create Firebase Authentication account
            auth.createUserWithEmailAndPassword(email, password)
                    .addOnSuccessListener(result -> {

                        if (result.getUser() == null) {
                            buttonCreateProfile.setEnabled(true);

                            Toast.makeText(this,
                                    "Account creation failed. Please try again.",
                                    Toast.LENGTH_LONG).show();
                            return;
                        }

                        String uid = result.getUser().getUid();

                        // Prepare user profile data
                        Map<String, Object> user = new HashMap<>();
                        user.put("email", email);
                        user.put("fullName", name);
                        user.put("username", username);

                        // Save profile to Firestore
                        db.collection("users")
                                .document(uid)
                                .set(user)
                                .addOnSuccessListener(unused -> {

                                    Toast.makeText(this,
                                            "Account created successfully!",
                                            Toast.LENGTH_SHORT).show();

                                    // Navigate to Home screen
                                    Intent intent = new Intent(
                                            CreateProfileActivity.this,
                                            MainActivity.class
                                    );

                                    intent.setFlags(
                                            Intent.FLAG_ACTIVITY_NEW_TASK
                                                    | Intent.FLAG_ACTIVITY_CLEAR_TASK
                                    );

                                    startActivity(intent);
                                    finish();
                                })
                                .addOnFailureListener(e -> {

                                    buttonCreateProfile.setEnabled(true);

                                    Toast.makeText(this,
                                            "Profile save failed: "
                                                    + e.getMessage(),
                                            Toast.LENGTH_LONG).show();
                                });
                    })
                    .addOnFailureListener(e -> {

                        buttonCreateProfile.setEnabled(true);

                        Toast.makeText(this,
                                "Account creation failed: "
                                        + e.getMessage(),
                                Toast.LENGTH_LONG).show();
                    });
        });
    }
}