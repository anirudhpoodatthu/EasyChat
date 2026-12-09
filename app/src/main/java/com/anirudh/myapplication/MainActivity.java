package com.anirudh.myapplication;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.ListenerRegistration;
import android.content.Intent;
import android.widget.Button;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import android.Manifest;
import android.content.pm.PackageManager;
import android.os.Build;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.core.content.ContextCompat;

import com.google.firebase.messaging.FirebaseMessaging;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.auth.FirebaseAuth;
public class MainActivity extends AppCompatActivity {

    private Button buttonFindUsers;
    private Button buttonCreateGroup;
    private TextView emptyChats;
    private Button buttonChatsTab;
    private Button buttonGroupsTab;
    private Button buttonAdmin;

    private RecyclerView recyclerIndividualChats;
    private RecyclerView recyclerGroups;

    private FirebaseAuth auth;
    private FirebaseFirestore db;

    private ConversationAdapter individualAdapter;
    private ConversationAdapter groupAdapter;

    private ListenerRegistration chatsAsUser1Listener;
    private ListenerRegistration chatsAsUser2Listener;
    private ListenerRegistration groupListener;

    private String currentUserId;

    private final Map<String, ConversationAdapter.Conversation>
            directConversations = new HashMap<>();

    private final List<ConversationAdapter.Conversation>
            groupConversations = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        Button buttonEditProfile = findViewById(R.id.buttonEditProfile);

        buttonEditProfile.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, EditProfileActivity.class);
            startActivity(intent);
        });

        buttonFindUsers = findViewById(R.id.buttonFindUsers);
        buttonChatsTab = findViewById(R.id.buttonChatsTab);
        buttonGroupsTab = findViewById(R.id.buttonGroupsTab);
        buttonAdmin = findViewById(R.id.buttonAdmin);
        buttonCreateGroup = findViewById(R.id.buttonCreateGroup);
        emptyChats = findViewById(R.id.emptyChats);

        recyclerIndividualChats =
                findViewById(R.id.recyclerIndividualChats);

        recyclerGroups = findViewById(R.id.recyclerGroups);

        auth = FirebaseAuth.getInstance();
        db = FirebaseFirestore.getInstance();

        if (auth.getCurrentUser() == null) {
            startActivity(new Intent(this, WelcomeActivity.class));
            finish();
            return;
        }

        currentUserId = auth.getCurrentUser().getUid();
        checkCurrentAccountStatus();

        individualAdapter = new ConversationAdapter();
        groupAdapter = new ConversationAdapter();

        recyclerIndividualChats.setLayoutManager(
                new LinearLayoutManager(this));

        recyclerGroups.setLayoutManager(
                new LinearLayoutManager(this));

        recyclerIndividualChats.setAdapter(individualAdapter);
        recyclerGroups.setAdapter(groupAdapter);

        buttonFindUsers.setOnClickListener(v ->
                startActivity(new Intent(
                        MainActivity.this,
                        FindUsersActivity.class)));

        buttonCreateGroup.setOnClickListener(v ->
                startActivity(new Intent(
                        MainActivity.this,
                        CreateGroupActivity.class)));

        buttonChatsTab.setOnClickListener(v -> showHomeTab(false));
        buttonGroupsTab.setOnClickListener(v -> showHomeTab(true));
        buttonAdmin.setOnClickListener(v ->
                startActivity(new Intent(MainActivity.this, AdminActivity.class)));

        showHomeTab(false);
        checkAdministratorRole();
        refreshHomeLists();
    }

    @Override
    protected void onStart() {
        super.onStart();

        if (currentUserId != null) {
            loadDirectChats();
            loadGroups();
        }
    }

    private void checkCurrentAccountStatus() {
        db.collection("users").document(currentUserId).get()
                .addOnSuccessListener(document -> {
                    boolean blocked = Boolean.TRUE.equals(document.getBoolean("blocked"));
                    boolean removed = Boolean.TRUE.equals(document.getBoolean("adminRemoved"));
                    if (blocked || removed) {
                        FirebaseAuth.getInstance().signOut();
                        Toast.makeText(this, "This account has been disabled by an administrator.", Toast.LENGTH_LONG).show();
                        startActivity(new Intent(this, WelcomeActivity.class));
                        finish();
                    }
                });
    }

    private void checkAdministratorRole() {
        buttonAdmin.setVisibility(View.GONE);
        if (currentUserId == null) return;
        db.collection("users").document(currentUserId).get()
                .addOnSuccessListener(document -> {
                    if (document.exists() && "admin".equalsIgnoreCase(document.getString("role"))) {
                        buttonAdmin.setVisibility(View.VISIBLE);
                    }
                });
    }

    private void showHomeTab(boolean showGroups) {
        recyclerIndividualChats.setVisibility(showGroups ? View.GONE : View.VISIBLE);
        recyclerGroups.setVisibility(showGroups ? View.VISIBLE : View.GONE);
        findViewById(R.id.emptyChats).setVisibility(View.GONE);
        buttonChatsTab.setBackgroundTintList(android.content.res.ColorStateList.valueOf(showGroups ? 0xFFE3EBFF : 0xFF246BFD));
        buttonChatsTab.setTextColor(showGroups ? 0xFF2457B2 : 0xFFFFFFFF);
        buttonGroupsTab.setBackgroundTintList(android.content.res.ColorStateList.valueOf(showGroups ? 0xFF246BFD : 0xFFE3EBFF));
        buttonGroupsTab.setTextColor(showGroups ? 0xFFFFFFFF : 0xFF2457B2);
        TextView heading = findViewById(R.id.listHeading);
        heading.setText(showGroups ? "Your Groups" : "Your Chats");
        updateEmptyState(showGroups);
    }

    private void updateEmptyState(boolean showGroups) {
        boolean empty = showGroups ? groupConversations.isEmpty() : directConversations.isEmpty();
        emptyChats.setText(showGroups ? "No groups yet. Create a group to get started." : "No chats yet. Start a new conversation.");
        emptyChats.setVisibility(empty ? View.VISIBLE : View.GONE);
        if (empty) {
            recyclerIndividualChats.setVisibility(showGroups ? View.GONE : View.VISIBLE);
            recyclerGroups.setVisibility(showGroups ? View.VISIBLE : View.GONE);
        }
    }

    private void loadDirectChats() {
        removeChatListeners();

        directConversations.clear();
        refreshHomeLists();

        // Chats where the current user is user1Id.
        chatsAsUser1Listener = db.collection("chats")
                .whereEqualTo("user1Id", currentUserId)
                .addSnapshotListener((snapshot, error) -> {

                    if (error != null) {
                        showError("Couldn't load individual chats: ", error);
                        return;
                    }

                    if (snapshot == null) return;

                    for (DocumentSnapshot document :
                            snapshot.getDocuments()) {
                        processDirectChat(document);
                    }

                    refreshHomeLists();
                });

        // Chats where the current user is user2Id.
        chatsAsUser2Listener = db.collection("chats")
                .whereEqualTo("user2Id", currentUserId)
                .addSnapshotListener((snapshot, error) -> {

                    if (error != null) {
                        showError("Couldn't load individual chats: ", error);
                        return;
                    }

                    if (snapshot == null) return;

                    for (DocumentSnapshot document :
                            snapshot.getDocuments()) {
                        processDirectChat(document);
                    }

                    refreshHomeLists();
                });
    }

    private void registerForPushNotifications() {
        if (FirebaseAuth.getInstance().getCurrentUser() == null) {
            return;
        }

        if (Build.VERSION.SDK_INT >= 33
                && ContextCompat.checkSelfPermission(
                this,
                Manifest.permission.POST_NOTIFICATIONS)
                != PackageManager.PERMISSION_GRANTED) {

            requestNotificationPermission.launch(
                    Manifest.permission.POST_NOTIFICATIONS);
            return;
        }

        saveFcmToken();
    }

    private final ActivityResultLauncher<String> requestNotificationPermission =
            registerForActivityResult(
                    new ActivityResultContracts.RequestPermission(),
                    granted -> {
                        if (granted) {
                            saveFcmToken();
                        }
                    });

    private void saveFcmToken() {
        if (FirebaseAuth.getInstance().getCurrentUser() == null) {
            return;
        }

        String uid = FirebaseAuth.getInstance().getCurrentUser().getUid();

        FirebaseMessaging.getInstance().getToken()
                .addOnSuccessListener(token -> {
                    FirebaseFirestore.getInstance()
                            .collection("users")
                            .document(uid)
                            .update("fcmToken", token)
                            .addOnFailureListener(e ->
                                    android.util.Log.e(
                                            "EasyChatFCM",
                                            "Could not save FCM token",
                                            e));
                })
                .addOnFailureListener(e ->
                        android.util.Log.e(
                                "EasyChatFCM",
                                "Could not get FCM token",
                                e));
    }

    private void processDirectChat(DocumentSnapshot document) {
        String user1Id = document.getString("user1Id");
        String user2Id = document.getString("user2Id");

        if (user1Id == null || user2Id == null) return;

        String otherId;

        if (currentUserId.equals(user1Id)) {
            otherId = user2Id;
        } else if (currentUserId.equals(user2Id)) {
            otherId = user1Id;
        } else {
            return;
        }

        String lastMessage = document.getString("lastMessage");

        if (lastMessage == null || lastMessage.trim().isEmpty()) {
            lastMessage = "Start chatting";
        }

        final String otherUserId = otherId;
        final String message = lastMessage;
        final String chatId = document.getId();

        // Preserve the existing entry until the profile request completes.
        ConversationAdapter.Conversation existing =
                directConversations.get(chatId);

        db.collection("users")
                .document(otherUserId)
                .get()
                .addOnSuccessListener(userDocument -> {

                    if (!userDocument.exists()) return;

                    String name = userDocument.getString("fullName");

                    if (name == null || name.trim().isEmpty()) {
                        name = userDocument.getString("username");
                    }

                    if (name == null || name.trim().isEmpty()) {
                        name = userDocument.getString("email");
                    }

                    if (name == null || name.trim().isEmpty()) {
                        name = "User";
                    }

                    directConversations.put(
                            chatId,
                            new ConversationAdapter.Conversation(
                                    otherUserId, name, message));

                    refreshHomeLists();
                })
                .addOnFailureListener(e ->
                        Toast.makeText(this,
                                "Couldn't load user profile: "
                                        + e.getMessage(),
                                Toast.LENGTH_SHORT).show());
    }

    private void loadGroups() {
        if (groupListener != null) {
            groupListener.remove();
            groupListener = null;
        }

        groupConversations.clear();
        refreshHomeLists();

        // Ask Firestore only for groups containing this user.
        groupListener = db.collection("groups")
                .whereArrayContains("memberIds", currentUserId)
                .addSnapshotListener((snapshot, error) -> {

                    if (error != null) {
                        showError("Couldn't load groups: ", error);
                        return;
                    }

                    if (snapshot == null) return;

                    groupConversations.clear();

                    for (DocumentSnapshot document :
                            snapshot.getDocuments()) {

                        String groupName =
                                document.getString("groupName");

                        if (groupName == null
                                || groupName.trim().isEmpty()) {
                            groupName = "Unnamed group";
                        }

                        String lastMessage =
                                document.getString("lastMessage");

                        if (lastMessage == null
                                || lastMessage.trim().isEmpty()) {
                            lastMessage = "Group conversation";
                        }

                        groupConversations.add(
                                new ConversationAdapter.Conversation(
                                        document.getId(),
                                        groupName,
                                        lastMessage,
                                        true));
                    }

                    refreshHomeLists();
                });
    }

    private void refreshHomeLists() {
        if (individualAdapter == null || groupAdapter == null) return;

        List<ConversationAdapter.Conversation> directList =
                new ArrayList<>(directConversations.values());

        List<ConversationAdapter.Conversation> groupsList =
                new ArrayList<>(groupConversations);

        individualAdapter.setConversations(directList);
        groupAdapter.setConversations(groupsList);

        boolean showGroups = recyclerGroups.getVisibility() == View.VISIBLE;
        recyclerIndividualChats.setVisibility(showGroups ? View.GONE : View.VISIBLE);
        recyclerGroups.setVisibility(showGroups ? View.VISIBLE : View.GONE);
        updateEmptyState(showGroups);
    }

    private void showError(String prefix, Exception error) {
        Toast.makeText(this,
                prefix + error.getMessage(),
                Toast.LENGTH_LONG).show();
    }

    private void removeChatListeners() {
        if (chatsAsUser1Listener != null) {
            chatsAsUser1Listener.remove();
            chatsAsUser1Listener = null;
        }

        if (chatsAsUser2Listener != null) {
            chatsAsUser2Listener.remove();
            chatsAsUser2Listener = null;
        }
    }

    @Override
    protected void onStop() {
        super.onStop();

        removeChatListeners();

        if (groupListener != null) {
            groupListener.remove();
            groupListener = null;
        }
    }
}
