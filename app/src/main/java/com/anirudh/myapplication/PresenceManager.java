package com.anirudh.myapplication;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ServerValue;
import com.google.firebase.database.ValueEventListener;

import java.util.HashMap;
import java.util.Map;

public class PresenceManager {

    private final FirebaseDatabase database;
    private DatabaseReference connectedRef;
    private DatabaseReference statusRef;

    private ValueEventListener connectionListener;
    private String trackedUserId;
    private boolean active = false;

    public PresenceManager() {
        database = FirebaseDatabase.getInstance();
        connectedRef = database.getReference(".info/connected");
    }

    public void startPresence() {
        String uid = FirebaseAuth.getInstance().getUid();

        if (uid == null) {
            return;
        }

        if (active && uid.equals(trackedUserId)) {
            return;
        }

        stopConnectionListenerOnly();

        trackedUserId = uid;
        statusRef = database.getReference("status").child(uid);
        active = true;

        connectionListener = new ValueEventListener() {
            @Override
            public void onDataChange(DataSnapshot snapshot) {
                if (!active || statusRef == null) {
                    return;
                }

                Boolean connected = snapshot.getValue(Boolean.class);

                if (Boolean.TRUE.equals(connected)) {
                    Map<String, Object> offline = new HashMap<>();
                    offline.put("state", "offline");
                    offline.put("last_changed", ServerValue.TIMESTAMP);

                    // Server records offline if this client disconnects unexpectedly.
                    statusRef.onDisconnect().setValue(offline)
                            .addOnSuccessListener(unused -> {
                                if (!active || statusRef == null) {
                                    return;
                                }

                                Map<String, Object> online = new HashMap<>();
                                online.put("state", "online");
                                online.put("last_changed",
                                        ServerValue.TIMESTAMP);

                                statusRef.setValue(online);
                            });
                }
            }

            @Override
            public void onCancelled(DatabaseError error) {
                // Check Firebase Console and database rules if this occurs.
            }
        };

        connectedRef.addValueEventListener(connectionListener);
    }

    public void stopPresence() {
        active = false;
        stopConnectionListenerOnly();

        if (statusRef != null) {
            Map<String, Object> offline = new HashMap<>();
            offline.put("state", "offline");
            offline.put("last_changed", ServerValue.TIMESTAMP);

            statusRef.setValue(offline);
        }

        trackedUserId = null;
        statusRef = null;
    }

    private void stopConnectionListenerOnly() {
        if (connectionListener != null && connectedRef != null) {
            connectedRef.removeEventListener(connectionListener);
            connectionListener = null;
        }
    }
}
