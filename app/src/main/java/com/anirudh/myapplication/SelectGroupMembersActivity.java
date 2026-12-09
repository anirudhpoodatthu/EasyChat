
package com.anirudh.myapplication;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FieldValue;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class SelectGroupMembersActivity extends AppCompatActivity {

    private RecyclerView recyclerUsers;
    private Button buttonCreateGroup;
    private FirebaseFirestore db;
    private String groupName;

    private final List<UserItem> users = new ArrayList<>();
    private final List<String> selectedUserIds = new ArrayList<>();

    private GroupMemberAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_select_group_members);

        groupName = getIntent().getStringExtra("groupName");

        if (groupName == null || groupName.trim().isEmpty()) {
            Toast.makeText(this, "Group name is missing",
                    Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        db = FirebaseFirestore.getInstance();

        recyclerUsers = findViewById(R.id.recyclerGroupUsers);
        buttonCreateGroup = findViewById(R.id.buttonCreateGroupFinal);

        recyclerUsers.setLayoutManager(new LinearLayoutManager(this));

        adapter = new GroupMemberAdapter(users, selectedUserIds);
        recyclerUsers.setAdapter(adapter);

        buttonCreateGroup.setOnClickListener(v -> createGroup());

        loadUsers();
    }

    private void loadUsers() {
        String currentUid = FirebaseAuth.getInstance().getUid();

        db.collection("users")
                .get()
                .addOnSuccessListener(snapshot -> {
                    users.clear();

                    for (DocumentSnapshot doc : snapshot.getDocuments()) {
                        if (doc.getId().equals(currentUid)) {
                            continue;
                        }

                        Map<String, Object> data = doc.getData();

                        if (data == null) {
                            continue;
                        }

                        String fullName = (String) data.get("fullName");
                        String username = (String) data.get("username");
                        String email = (String) data.get("email");

                        String displayName = fullName;

                        if (displayName == null || displayName.trim().isEmpty()) {
                            displayName = username;
                        }

                        if (displayName == null || displayName.trim().isEmpty()) {
                            displayName = email;
                        }

                        if (displayName == null || displayName.trim().isEmpty()) {
                            displayName = "EasyChat User";
                        }

                        users.add(new UserItem(doc.getId(), displayName));
                    }

                    adapter.notifyDataSetChanged();

                    if (users.isEmpty()) {
                        Toast.makeText(this,
                                "No other registered users found",
                                Toast.LENGTH_LONG).show();
                    }
                })
                .addOnFailureListener(e ->
                        Toast.makeText(this,
                                "Could not load users: " + e.getMessage(),
                                Toast.LENGTH_LONG).show());
    }

    private void createGroup() {
        if (selectedUserIds.isEmpty()) {
            Toast.makeText(this,
                    "Select at least one member",
                    Toast.LENGTH_SHORT).show();
            return;
        }

        String currentUid = FirebaseAuth.getInstance().getUid();

        if (currentUid == null) {
            Toast.makeText(this,
                    "Please log in again",
                    Toast.LENGTH_SHORT).show();
            return;
        }

        List<String> memberIds = new ArrayList<>(selectedUserIds);

        // Add the creator as a group member.
        if (!memberIds.contains(currentUid)) {
            memberIds.add(currentUid);
        }

        Map<String, Object> group = new HashMap<>();
        group.put("groupName", groupName.trim());
        group.put("createdBy", currentUid);
        group.put("memberIds", memberIds);
        group.put("createdAt", FieldValue.serverTimestamp());
        group.put("lastMessage", "Group created");
        group.put("lastMessageTime", FieldValue.serverTimestamp());

        buttonCreateGroup.setEnabled(false);

        db.collection("groups")
                .add(group)
                .addOnSuccessListener(documentReference -> {
                    Toast.makeText(this,
                            "Group created successfully!",
                            Toast.LENGTH_SHORT).show();

                    Intent intent = new Intent(
                            SelectGroupMembersActivity.this,
                            MainActivity.class
                    );

                    intent.addFlags(
                            Intent.FLAG_ACTIVITY_CLEAR_TOP
                                    | Intent.FLAG_ACTIVITY_SINGLE_TOP
                    );

                    startActivity(intent);
                    finish();
                })
                .addOnFailureListener(e -> {
                    buttonCreateGroup.setEnabled(true);

                    Toast.makeText(this,
                            "Group creation failed: " + e.getMessage(),
                            Toast.LENGTH_LONG).show();
                });
    }

    public static class UserItem {
        public String uid;
        public String name;
        public boolean selected;

        public UserItem(String uid, String name) {
            this.uid = uid;
            this.name = name;
            this.selected = false;
        }
    }
}
