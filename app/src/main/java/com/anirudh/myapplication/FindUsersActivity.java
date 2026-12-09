package com.anirudh.myapplication;

import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.widget.EditText;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class FindUsersActivity extends AppCompatActivity {

    private EditText editSearchUser;
    private ProgressBar progressFindUsers;
    private TextView textNoUsers;
    private RecyclerView recyclerUsers;
    private UserAdapter userAdapter;

    private final List<Map<String, Object>> loadedUsers = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_find_users);

        editSearchUser = findViewById(R.id.editSearchUser);
        progressFindUsers = findViewById(R.id.progressFindUsers);
        textNoUsers = findViewById(R.id.textNoUsers);
        recyclerUsers = findViewById(R.id.recyclerUsers);

        userAdapter = new UserAdapter();
        recyclerUsers.setLayoutManager(new LinearLayoutManager(this));
        recyclerUsers.setAdapter(userAdapter);

        editSearchUser.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                userAdapter.filter(s.toString());
                updateEmptyMessage(s.toString());
            }

            @Override
            public void afterTextChanged(Editable s) {}
        });

        loadUsers();
    }

    private void loadUsers() {
        progressFindUsers.setVisibility(View.VISIBLE);
        textNoUsers.setText("Loading users...");

        FirebaseFirestore.getInstance()
                .collection("users")
                .get()
                .addOnSuccessListener(snapshot -> {
                    loadedUsers.clear();

                    String currentUid = FirebaseAuth.getInstance()
                            .getCurrentUser() == null ? "" :
                            FirebaseAuth.getInstance().getCurrentUser().getUid();

                    for (QueryDocumentSnapshot document : snapshot) {
                        if (document.getId().equals(currentUid)) {
                            continue;
                        }

                        Map<String, Object> user = new HashMap<>(document.getData());
                        user.put("uid", document.getId());
                        loadedUsers.add(user);
                    }

                    userAdapter.setUsers(loadedUsers);
                    progressFindUsers.setVisibility(View.GONE);
                    updateEmptyMessage(editSearchUser.getText().toString());
                })
                .addOnFailureListener(e -> {
                    progressFindUsers.setVisibility(View.GONE);
                    textNoUsers.setText("Couldn't load users. Please try again.");
                    Toast.makeText(this,
                            "Failed to load users: " + e.getMessage(),
                            Toast.LENGTH_LONG).show();
                });
    }

    private void updateEmptyMessage(String query) {
        if (progressFindUsers.getVisibility() == View.VISIBLE) {
            return;
        }

        if (userAdapter.getItemCount() == 0) {
            textNoUsers.setVisibility(View.VISIBLE);
            textNoUsers.setText(query.trim().isEmpty()
                    ? "No other users found yet."
                    : "No users match your search.");
        } else {
            textNoUsers.setVisibility(View.GONE);
        }
    }
}
