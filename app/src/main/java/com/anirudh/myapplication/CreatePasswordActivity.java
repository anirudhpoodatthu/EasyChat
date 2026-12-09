package com.anirudh.myapplication;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class CreatePasswordActivity extends AppCompatActivity {

    private EditText editTextPassword;
    private EditText editTextConfirmPassword;
    private Button Buttonnext;
    private String email;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_create_password);

        email = getIntent().getStringExtra("email");

        editTextPassword = findViewById(R.id.editTextPassword);
        editTextConfirmPassword =
                findViewById(R.id.editTextConfirmPassword);
        Buttonnext = findViewById(R.id.Buttonnext);

        Buttonnext.setOnClickListener(v -> {
            String password =
                    editTextPassword.getText().toString();
            String confirmPassword =
                    editTextConfirmPassword.getText().toString();

            if (email == null || email.trim().isEmpty()) {
                Toast.makeText(this,
                        "Email is missing. Please start again.",
                        Toast.LENGTH_LONG).show();
                return;
            }

            if (password.isEmpty()) {
                editTextPassword.setError("Enter a password");
                return;
            }

            if (password.length() < 6) {
                editTextPassword.setError(
                        "Password must contain at least 6 characters");
                return;
            }

            if (!password.equals(confirmPassword)) {
                editTextConfirmPassword.setError(
                        "Passwords do not match");
                return;
            }

            Intent intent = new Intent(
                    CreatePasswordActivity.this,
                    CreateProfileActivity.class
            );

            intent.putExtra("email", email);
            intent.putExtra("password", password);

            startActivity(intent);
        });
    }
}
