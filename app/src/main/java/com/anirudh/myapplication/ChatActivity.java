package com.anirudh.myapplication;

import android.content.ContentResolver;
import android.net.Uri;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.CollectionReference;
import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.ListenerRegistration;
import com.google.firebase.firestore.Query;
import com.google.firebase.firestore.SetOptions;

import org.json.JSONObject;

import java.io.DataOutputStream;
import java.io.InputStream;
import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.io.IOException;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class ChatActivity extends AppCompatActivity {

    private static final String CLOUD_NAME = "vw3ndtnj";
    private static final String UPLOAD_PRESET = "easychat_unsigned";
    private static final int MAX_IMAGE_SIZE = 5 * 1024 * 1024;

    private TextView textChatName;
    private EditText editMessage;
    private EditText editSearchMessages;
    private Button buttonSend;
    private Button buttonSearchMessages;
    private ImageButton buttonAttachImage;
    private RecyclerView recyclerMessages;

    private FirebaseAuth auth;
    private FirebaseFirestore db;

    private String currentUserId;
    private String receiverId;
    private String receiverName;
    private String conversationId;
    private String groupId;

    private boolean isGroup;
    private boolean chatReady = false;
    private boolean uploadingImage = false;

    private MessageAdapter messageAdapter;
    private CollectionReference messagesRef;
    private ListenerRegistration messageListener;

    private ActivityResultLauncher<String> imagePickerLauncher;

    private final ExecutorService uploadExecutor =
            Executors.newSingleThreadExecutor();

    private final List<ChatMessage> allMessages = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_chat);

        textChatName = findViewById(R.id.textChatName);
        Button buttonReportUser = findViewById(R.id.buttonReportUser);
        buttonReportUser.setOnClickListener(v -> reportCurrentUser());
        editMessage = findViewById(R.id.editMessage);
        editSearchMessages = findViewById(R.id.editSearchMessages);
        buttonSend = findViewById(R.id.buttonSend);
        buttonSearchMessages = findViewById(R.id.buttonSearchMessages);
        buttonAttachImage = findViewById(R.id.buttonAttachImage);
        recyclerMessages = findViewById(R.id.recyclerMessages);

        auth = FirebaseAuth.getInstance();
        db = FirebaseFirestore.getInstance();

        imagePickerLauncher = registerForActivityResult(
                new ActivityResultContracts.GetContent(),
                uri -> {
                    if (uri != null) {
                        uploadImage(uri);
                    }
                }
        );

        if (auth.getCurrentUser() == null) {
            Toast.makeText(this, "Please log in first",
                    Toast.LENGTH_LONG).show();
            finish();
            return;
        }

        currentUserId = auth.getCurrentUser().getUid();
        isGroup = getIntent().getBooleanExtra("isGroup", false);
        receiverName = getIntent().getStringExtra("userName");

        if (receiverName != null && !receiverName.isEmpty()) {
            textChatName.setText(receiverName);
        }

        messageAdapter = new MessageAdapter(currentUserId);

        LinearLayoutManager layoutManager = new LinearLayoutManager(this);
        layoutManager.setStackFromEnd(true);

        recyclerMessages.setLayoutManager(layoutManager);
        recyclerMessages.setAdapter(messageAdapter);

        buttonSend.setEnabled(false);
        buttonAttachImage.setEnabled(false);

        buttonSend.setOnClickListener(v -> sendMessage());

        buttonAttachImage.setOnClickListener(v -> {
            if (!chatReady) {
                Toast.makeText(this, "Chat is still loading",
                        Toast.LENGTH_SHORT).show();
                return;
            }

            if (uploadingImage) {
                Toast.makeText(this, "An image is already uploading",
                        Toast.LENGTH_SHORT).show();
                return;
            }

            imagePickerLauncher.launch("image/*");
        });

        buttonSearchMessages.setOnClickListener(v -> searchMessages());

        if (isGroup) {
            buttonReportUser.setVisibility(android.view.View.GONE);
            groupId = getIntent().getStringExtra("groupId");

            if (groupId == null || groupId.isEmpty()) {
                Toast.makeText(this, "Invalid group",
                        Toast.LENGTH_LONG).show();
                finish();
                return;
            }

            prepareGroupChat();

        } else {
            receiverId = getIntent().getStringExtra("userId");

            if (receiverId == null || receiverId.isEmpty()
                    || receiverId.equals(currentUserId)) {
                Toast.makeText(this, "Invalid chat user",
                        Toast.LENGTH_LONG).show();
                finish();
                return;
            }

            conversationId = currentUserId.compareTo(receiverId) < 0
                    ? currentUserId + "_" + receiverId
                    : receiverId + "_" + currentUserId;

            prepareDirectChat();
        }
    }

    private void reportCurrentUser() {
        if (isGroup || receiverId == null || currentUserId == null) return;
        Map<String, Object> report = new HashMap<>();
        report.put("reporterUserId", currentUserId);
        report.put("reportedUserId", receiverId);
        report.put("reason", "Reported from chat");
        report.put("createdAt", System.currentTimeMillis());
        report.put("status", "open");
        db.collection("reports").add(report)
                .addOnSuccessListener(ref -> Toast.makeText(this, "Report submitted to administrators", Toast.LENGTH_LONG).show())
                .addOnFailureListener(this::showChatError);
    }

    private void prepareDirectChat() {

        String user1Id = currentUserId.compareTo(receiverId) < 0
                ? currentUserId : receiverId;

        String user2Id = currentUserId.compareTo(receiverId) < 0
                ? receiverId : currentUserId;

        Map<String, Object> conversation = new HashMap<>();
        conversation.put("user1Id", user1Id);
        conversation.put("user2Id", user2Id);

        DocumentReference chatRef = db.collection("chats")
                .document(conversationId);

        chatRef.get().addOnSuccessListener(snapshot -> {

            if (!snapshot.exists()) {
                conversation.put("lastMessage", "");
                conversation.put("lastMessageTime", 0L);

                chatRef.set(conversation)
                        .addOnSuccessListener(unused ->
                                initializeDirectMessages())
                        .addOnFailureListener(this::showChatError);

            } else {
                initializeDirectMessages();
            }

        }).addOnFailureListener(this::showChatError);
    }

    private void initializeDirectMessages() {

        messagesRef = db.collection("chats")
                .document(conversationId)
                .collection("messages");

        chatReady = true;
        buttonSend.setEnabled(true);
        buttonAttachImage.setEnabled(true);
        listenForMessages();
    }

    private void prepareGroupChat() {

        DocumentReference groupRef = db.collection("groups")
                .document(groupId);

        groupRef.get().addOnSuccessListener(groupDocument -> {

            if (!groupDocument.exists()) {
                Toast.makeText(this, "Group not found",
                        Toast.LENGTH_LONG).show();
                finish();
                return;
            }

            List<?> memberIds = (List<?>) groupDocument.get("memberIds");

            if (memberIds == null || !memberIds.contains(currentUserId)) {
                Toast.makeText(this,
                        "You are not a member of this group",
                        Toast.LENGTH_LONG).show();
                finish();
                return;
            }

            messagesRef = groupRef.collection("messages");

            chatReady = true;
            buttonSend.setEnabled(true);
            buttonAttachImage.setEnabled(true);
            listenForMessages();

        }).addOnFailureListener(this::showChatError);
    }

    private void sendMessage() {

        String messageText = editMessage.getText().toString().trim();

        if (messageText.isEmpty()) {
            editMessage.setError("Type a message");
            return;
        }

        if (!chatReady || messagesRef == null) {
            Toast.makeText(this, "Chat is still loading",
                    Toast.LENGTH_SHORT).show();
            return;
        }

        buttonSend.setEnabled(false);

        long timestamp = System.currentTimeMillis();

        Map<String, Object> message = new HashMap<>();
        message.put("senderId", currentUserId);
        message.put("message", messageText);
        message.put("messageType", "text");
        message.put("timestamp", timestamp);

        if (!isGroup) {
            message.put("receiverId", receiverId);
        }

        messagesRef.add(message)
                .addOnSuccessListener(documentReference ->
                        updateLastMessage(messageText, timestamp))
                .addOnFailureListener(e -> {
                    buttonSend.setEnabled(true);
                    showChatError(e);
                });
    }

    private void uploadImage(Uri imageUri) {

        if (!chatReady || messagesRef == null || uploadingImage) {
            return;
        }

        uploadingImage = true;
        buttonAttachImage.setEnabled(false);

        Toast.makeText(this, "Uploading image...",
                Toast.LENGTH_SHORT).show();

        uploadExecutor.execute(() -> {
            try {
                String imageUrl = uploadToCloudinary(imageUri);

                runOnUiThread(() -> {
                    if (isFinishing() || isDestroyed()) {
                        return;
                    }

                    saveImageMessage(imageUrl);
                });

            } catch (Exception e) {
                runOnUiThread(() -> {
                    uploadingImage = false;
                    buttonAttachImage.setEnabled(chatReady);

                    if (!isFinishing() && !isDestroyed()) {
                        Toast.makeText(this,
                                "Image upload failed: " + e.getMessage(),
                                Toast.LENGTH_LONG).show();
                    }
                });
            }
        });
    }

    private String uploadToCloudinary(Uri imageUri) throws Exception {

        ContentResolver resolver = getContentResolver();

        String mimeType = resolver.getType(imageUri);

        if (mimeType == null || !mimeType.startsWith("image/")) {
            throw new IOException("Please select a valid image");
        }

        HttpURLConnection connection = null;
        String boundary = "----EasyChat" + UUID.randomUUID();

        try {
            URL url = new URL(
                    "https://api.cloudinary.com/v1_1/"
                            + CLOUD_NAME + "/image/upload"
            );

            connection = (HttpURLConnection) url.openConnection();
            connection.setRequestMethod("POST");
            connection.setDoOutput(true);
            connection.setConnectTimeout(15000);
            connection.setReadTimeout(30000);
            connection.setRequestProperty(
                    "Content-Type",
                    "multipart/form-data; boundary=" + boundary
            );

            try (DataOutputStream output =
                         new DataOutputStream(connection.getOutputStream())) {

                writeFormField(output, boundary,
                        "upload_preset", UPLOAD_PRESET);

                output.writeBytes("--" + boundary + "\r\n");
                output.writeBytes(
                        "Content-Disposition: form-data; name=\"file\"; "
                                + "filename=\"easychat_image\"\r\n"
                );
                output.writeBytes(
                        "Content-Type: " + mimeType + "\r\n\r\n"
                );

                try (InputStream input =
                             resolver.openInputStream(imageUri)) {

                    if (input == null) {
                        throw new IOException(
                                "Cannot read the selected image");
                    }

                    byte[] buffer = new byte[8192];
                    int bytesRead;
                    int totalBytes = 0;

                    while ((bytesRead = input.read(buffer)) != -1) {
                        totalBytes += bytesRead;

                        if (totalBytes > MAX_IMAGE_SIZE) {
                            throw new IOException(
                                    "Image must be 5 MB or smaller");
                        }

                        output.write(buffer, 0, bytesRead);
                    }
                }

                output.writeBytes("\r\n");
                output.writeBytes("--" + boundary + "--\r\n");
                output.flush();
            }

            int responseCode = connection.getResponseCode();

            InputStream responseStream =
                    responseCode >= 200 && responseCode < 300
                            ? connection.getInputStream()
                            : connection.getErrorStream();

            if (responseStream == null) {
                throw new IOException(
                        "Cloudinary returned HTTP " + responseCode);
            }

            StringBuilder response = new StringBuilder();

            try (BufferedReader reader = new BufferedReader(
                    new InputStreamReader(responseStream))) {

                String line;

                while ((line = reader.readLine()) != null) {
                    response.append(line);
                }
            }

            JSONObject json = new JSONObject(response.toString());

            if (responseCode < 200 || responseCode >= 300) {
                String errorMessage = json.has("error")
                        ? json.getJSONObject("error").optString(
                        "message", "Upload rejected")
                        : "Upload rejected";

                throw new IOException(errorMessage);
            }

            String secureUrl = json.optString("secure_url", "");

            if (secureUrl.isEmpty()) {
                throw new IOException(
                        "Cloudinary did not return an image URL");
            }

            return secureUrl;

        } finally {
            if (connection != null) {
                connection.disconnect();
            }
        }
    }

    private void writeFormField(
            DataOutputStream output,
            String boundary,
            String fieldName,
            String value) throws IOException {

        output.writeBytes("--" + boundary + "\r\n");
        output.writeBytes(
                "Content-Disposition: form-data; name=\""
                        + fieldName + "\"\r\n\r\n"
        );
        output.writeBytes(value + "\r\n");
    }

    private void saveImageMessage(String imageUrl) {

        if (!chatReady || messagesRef == null) {
            uploadingImage = false;
            buttonAttachImage.setEnabled(chatReady);
            return;
        }

        long timestamp = System.currentTimeMillis();

        Map<String, Object> message = new HashMap<>();
        message.put("senderId", currentUserId);
        message.put("message", "");
        message.put("messageType", "image");
        message.put("imageUrl", imageUrl);
        message.put("timestamp", timestamp);

        if (!isGroup) {
            message.put("receiverId", receiverId);
        }

        messagesRef.add(message)
                .addOnSuccessListener(documentReference ->
                        updateLastMessage("[Image]", timestamp))
                .addOnFailureListener(e -> {
                    uploadingImage = false;
                    buttonAttachImage.setEnabled(chatReady);
                    showChatError(e);
                });
    }

    private void updateLastMessage(String messageText, long timestamp) {

        DocumentReference parentRef;

        if (isGroup) {
            parentRef = db.collection("groups").document(groupId);
        } else {
            parentRef = db.collection("chats").document(conversationId);
        }

        Map<String, Object> preview = new HashMap<>();
        preview.put("lastMessage", messageText);
        preview.put("lastMessageTime", timestamp);

        parentRef.set(preview, SetOptions.merge())
                .addOnCompleteListener(task -> {

                    editMessage.setText("");
                    buttonSend.setEnabled(chatReady);

                    if (uploadingImage) {
                        uploadingImage = false;
                        buttonAttachImage.setEnabled(chatReady);
                    }

                    if (!task.isSuccessful()) {
                        Exception error = task.getException();

                        Toast.makeText(this,
                                "Message sent, but preview update failed: "
                                        + (error != null
                                        ? error.getMessage()
                                        : "Unknown error"),
                                Toast.LENGTH_LONG).show();
                    }
                });
    }

    private void listenForMessages() {

        if (messagesRef == null) {
            return;
        }

        if (messageListener != null) {
            messageListener.remove();
        }

        messageListener = messagesRef
                .orderBy("timestamp", Query.Direction.ASCENDING)
                .addSnapshotListener((snapshot, error) -> {

                    if (error != null) {
                        Toast.makeText(this,
                                "Unable to load messages: "
                                        + error.getMessage(),
                                Toast.LENGTH_LONG).show();
                        return;
                    }

                    if (snapshot == null) {
                        return;
                    }

                    List<ChatMessage> messageList = new ArrayList<>();

                    for (DocumentSnapshot document :
                            snapshot.getDocuments()) {

                        ChatMessage message =
                                document.toObject(ChatMessage.class);

                        if (message != null) {
                            messageList.add(message);
                        }
                    }

                    allMessages.clear();
                    allMessages.addAll(messageList);

                    String searchQuery = editSearchMessages.getText()
                            .toString().trim();

                    if (searchQuery.isEmpty()) {

                        messageAdapter.setMessages(allMessages);

                        if (!allMessages.isEmpty()) {
                            recyclerMessages.scrollToPosition(
                                    allMessages.size() - 1);
                        }

                    } else {
                        displaySearchResults(searchQuery, false);
                    }
                });
    }

    private void searchMessages() {

        String query = editSearchMessages.getText().toString().trim();

        if (query.isEmpty()) {
            messageAdapter.setMessages(allMessages);

            if (!allMessages.isEmpty()) {
                recyclerMessages.scrollToPosition(allMessages.size() - 1);
            }

            return;
        }

        displaySearchResults(query, true);
    }

    private void displaySearchResults(
            String query, boolean showToast) {

        List<ChatMessage> matchingMessages = new ArrayList<>();
        String normalizedQuery = query.toLowerCase(Locale.ROOT);

        for (ChatMessage message : allMessages) {

            String text = message.getMessage();

            if (text != null && text.toLowerCase(Locale.ROOT)
                    .contains(normalizedQuery)) {
                matchingMessages.add(message);
            }
        }

        messageAdapter.setMessages(matchingMessages);

        if (matchingMessages.isEmpty()) {

            if (showToast) {
                Toast.makeText(this, "No matching messages found",
                        Toast.LENGTH_SHORT).show();
            }

        } else {

            recyclerMessages.scrollToPosition(0);

            if (showToast) {
                Toast.makeText(this,
                        matchingMessages.size() + " matching message(s)",
                        Toast.LENGTH_SHORT).show();
            }
        }
    }

    private void showChatError(Exception e) {

        buttonSend.setEnabled(false);

        Toast.makeText(this,
                "Chat error: " + e.getMessage(),
                Toast.LENGTH_LONG).show();
    }

    @Override
    protected void onStop() {
        super.onStop();

        if (messageListener != null) {
            messageListener.remove();
            messageListener = null;
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        uploadExecutor.shutdownNow();
    }
}

