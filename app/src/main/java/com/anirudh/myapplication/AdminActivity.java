package com.anirudh.myapplication;

import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;

import java.text.DateFormat;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;

/** Administrative tools. Access is shown only to accounts whose users/{uid}.role is "admin". */
public class AdminActivity extends AppCompatActivity {
    private FirebaseFirestore db;
    private String adminId;
    private LinearLayout usersContainer, reportsContainer, messagesContainer;

    @Override protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_admin);
        db = FirebaseFirestore.getInstance();
        if (FirebaseAuth.getInstance().getCurrentUser() == null) { finish(); return; }
        adminId = FirebaseAuth.getInstance().getCurrentUser().getUid();
        usersContainer = findViewById(R.id.adminUsersContainer);
        reportsContainer = findViewById(R.id.adminReportsContainer);
        messagesContainer = findViewById(R.id.adminMessagesContainer);
        findViewById(R.id.buttonAdminRefresh).setOnClickListener(v -> loadAll());
        db.collection("users").document(adminId).get().addOnSuccessListener(doc -> {
            if (!doc.exists() || !"admin".equalsIgnoreCase(doc.getString("role"))) {
                Toast.makeText(this, "Administrator access is not enabled for this account.", Toast.LENGTH_LONG).show();
                finish(); return;
            }
            loadAll();
        }).addOnFailureListener(e -> { Toast.makeText(this, "Could not verify administrator: " + e.getMessage(), Toast.LENGTH_LONG).show(); finish(); });
    }

    private void loadAll() { messagesContainer.removeAllViews(); loadUsers(); loadReports(); loadMessages("chats"); loadMessages("groups"); }

    private void loadUsers() {
        usersContainer.removeAllViews();
        db.collection("users").get().addOnSuccessListener(snapshot -> {
            if (snapshot.isEmpty()) addText(usersContainer, "No user profiles found.");
            for (DocumentSnapshot user : snapshot.getDocuments()) {
                String uid = user.getId();
                String name = firstNonEmpty(user.getString("fullName"), user.getString("username"), user.getString("email"), uid);
                boolean blocked = Boolean.TRUE.equals(user.getBoolean("blocked"));
                LinearLayout row = row();
                LinearLayout details = new LinearLayout(this); details.setOrientation(LinearLayout.VERTICAL);
                TextView title = text(name, 16, true); TextView sub = text(user.getString("email") == null ? uid : user.getString("email"), 12, false);
                details.addView(title); details.addView(sub);
                row.addView(details, new LinearLayout.LayoutParams(0, -2, 1));
                Button toggle = button(blocked ? "Unblock" : "Block");
                toggle.setOnClickListener(v -> db.collection("users").document(uid).update("blocked", !blocked)
                        .addOnSuccessListener(unused -> { Toast.makeText(this, blocked ? "User unblocked" : "User blocked", Toast.LENGTH_SHORT).show(); loadUsers(); })
                        .addOnFailureListener(e -> toastError(e)));
                row.addView(toggle);
                Button remove = button("Disable account");
                remove.setOnClickListener(v -> db.collection("users").document(uid).update("blocked", true, "adminRemoved", true)
                        .addOnSuccessListener(unused -> { Toast.makeText(this, "Account disabled. Firebase Authentication account deletion requires a trusted Admin SDK.", Toast.LENGTH_LONG).show(); loadUsers(); })
                        .addOnFailureListener(e -> toastError(e)));
                row.addView(remove);
                usersContainer.addView(row);
            }
        }).addOnFailureListener(this::toastError);
    }

    private void loadReports() {
        reportsContainer.removeAllViews();
        db.collection("reports").get().addOnSuccessListener(snapshot -> {
            if (snapshot.isEmpty()) addText(reportsContainer, "No reports submitted yet. Reports created from chat screens appear here.");
            for (DocumentSnapshot report : snapshot.getDocuments()) {
                String id = report.getId();
                String userId = report.getString("reportedUserId");
                String reason = firstNonEmpty(report.getString("reason"), report.getString("message"), "No reason supplied");
                LinearLayout row = row(); LinearLayout details = new LinearLayout(this); details.setOrientation(LinearLayout.VERTICAL);
                details.addView(text("Reported user: " + (userId == null ? "Unknown" : userId), 14, true));
                details.addView(text(reason, 13, false));
                row.addView(details, new LinearLayout.LayoutParams(0, -2, 1));
                Button block = button("Block user");
                block.setOnClickListener(v -> {
                    if (userId == null) { db.collection("reports").document(id).delete().addOnSuccessListener(x -> loadReports()); return; }
                    db.collection("users").document(userId).update("blocked", true)
                            .addOnSuccessListener(x -> Toast.makeText(this, "Reported user blocked", Toast.LENGTH_SHORT).show())
                            .addOnFailureListener(this::toastError);
                }); row.addView(block);
                Button dismiss = button("Dismiss"); dismiss.setOnClickListener(v -> db.collection("reports").document(id).delete().addOnSuccessListener(x -> loadReports()).addOnFailureListener(this::toastError)); row.addView(dismiss);
                reportsContainer.addView(row);
            }
        }).addOnFailureListener(this::toastError);
    }

    private void loadMessages(String parentCollection) {
        db.collection(parentCollection).get().addOnSuccessListener(parentSnapshot -> {
            for (DocumentSnapshot parent : parentSnapshot.getDocuments()) {
                parent.getReference().collection("messages").get().addOnSuccessListener(messages -> {
                    for (DocumentSnapshot message : messages.getDocuments()) {
                        String body = firstNonEmpty(message.getString("message"), message.getString("messageType"), "Media message");
                        String sender = message.getString("senderId");
                        LinearLayout row = row(); LinearLayout details = new LinearLayout(this); details.setOrientation(LinearLayout.VERTICAL);
                        details.addView(text(body, 14, true));
                        details.addView(text(parentCollection + "/" + parent.getId() + " • sender " + (sender == null ? "unknown" : sender), 11, false));
                        row.addView(details, new LinearLayout.LayoutParams(0, -2, 1));
                        Button delete = button("Delete message");
                        delete.setOnClickListener(v -> message.getReference().delete()
                                .addOnSuccessListener(unused -> { Toast.makeText(this, "Message deleted", Toast.LENGTH_SHORT).show(); row.setVisibility(View.GONE); })
                                .addOnFailureListener(this::toastError));
                        row.addView(delete); messagesContainer.addView(row);
                    }
                });
            }
        }).addOnFailureListener(this::toastError);
    }

    private LinearLayout row() { LinearLayout row = new LinearLayout(this); row.setOrientation(LinearLayout.HORIZONTAL); row.setGravity(Gravity.CENTER_VERTICAL); row.setPadding(10, 10, 10, 10); row.setBackgroundColor(0xFFFFFFFF); LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-1, -2); lp.bottomMargin = 6; row.setLayoutParams(lp); return row; }
    private TextView text(String value, int size, boolean bold) { TextView t = new TextView(this); t.setText(value == null ? "" : value); t.setTextColor(0xFF172B4D); t.setTextSize(size); if (bold) t.setTypeface(null, 1); t.setPadding(3, 3, 6, 3); return t; }
    private Button button(String value) { Button b = new Button(this); b.setText(value); b.setAllCaps(false); b.setTextSize(11); b.setMinWidth(0); b.setPadding(8, 0, 8, 0); b.setBackgroundTintList(android.content.res.ColorStateList.valueOf(0xFFE3EBFF)); b.setTextColor(0xFF2457B2); return b; }
    private void addText(LinearLayout target, String value) { target.addView(text(value, 13, false)); }
    private String firstNonEmpty(String... values) { for (String v : values) if (v != null && !v.trim().isEmpty()) return v; return "Unknown"; }
    private void toastError(Exception e) { Toast.makeText(this, "Action failed: " + e.getMessage(), Toast.LENGTH_LONG).show(); }
}
