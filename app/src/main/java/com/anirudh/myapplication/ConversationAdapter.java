package com.anirudh.myapplication;

import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.util.ArrayList;
import java.util.List;

public class ConversationAdapter
        extends RecyclerView.Adapter<ConversationAdapter.ConversationViewHolder> {

    public static class Conversation {
        public String userId;
        public String userName;
        public String lastMessage;
        public boolean isGroup;
        public String groupId;

        public Conversation(String userId, String userName, String lastMessage) {
            this.userId = userId;
            this.userName = userName;
            this.lastMessage = lastMessage;
            this.isGroup = false;
            this.groupId = null;
        }

        public Conversation(String groupId, String groupName,
                            String lastMessage, boolean isGroup) {
            this.userId = null;
            this.userName = groupName;
            this.lastMessage = lastMessage;
            this.isGroup = isGroup;
            this.groupId = groupId;
        }
    }

    private final List<Conversation> conversations = new ArrayList<>();

    public void setConversations(List<Conversation> newConversations) {
        conversations.clear();
        conversations.addAll(newConversations);
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ConversationViewHolder onCreateViewHolder(
            @NonNull ViewGroup parent, int viewType) {

        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_conversation, parent, false);

        return new ConversationViewHolder(view);
    }

    @Override
    public void onBindViewHolder(
            @NonNull ConversationViewHolder holder, int position) {

        removeStatusListener(holder);

        Conversation conversation = conversations.get(position);

        holder.textConversationName.setText(
                conversation.isGroup
                        ? "👥 " + conversation.userName
                        : conversation.userName
        );

        holder.textLastMessage.setText(conversation.lastMessage);

        if (conversation.isGroup) {
            if (holder.textUserStatus != null) {
                holder.textUserStatus.setVisibility(View.GONE);
            }
        } else {
            if (holder.textUserStatus != null) {
                holder.textUserStatus.setVisibility(View.VISIBLE);
                holder.textUserStatus.setText("Checking status...");
                holder.textUserStatus.setTextColor(
                        0xFF777777
                );

                if (conversation.userId != null
                        && !conversation.userId.isEmpty()) {

                    DatabaseReference statusRef =
                            FirebaseDatabase.getInstance()
                                    .getReference("status")
                                    .child(conversation.userId);

                    holder.statusRef = statusRef;

                    holder.statusListener = new ValueEventListener() {
                        @Override
                        public void onDataChange(
                                @NonNull DataSnapshot snapshot) {

                            if (holder.statusRef != statusRef
                                    || holder.getBindingAdapterPosition()
                                    == RecyclerView.NO_POSITION) {
                                return;
                            }

                            String state = snapshot.child("state")
                                    .getValue(String.class);

                            if ("online".equalsIgnoreCase(state)) {
                                holder.textUserStatus.setText("● Online");
                                holder.textUserStatus.setTextColor(
                                        0xFF16883D
                                );
                            } else {
                                holder.textUserStatus.setText("● Offline");
                                holder.textUserStatus.setTextColor(
                                        0xFF777777
                                );
                            }
                        }

                        @Override
                        public void onCancelled(
                                @NonNull DatabaseError error) {

                            if (holder.statusRef == statusRef) {
                                holder.textUserStatus.setText(
                                        "Status unavailable"
                                );
                            }
                        }
                    };

                    statusRef.addValueEventListener(holder.statusListener);
                } else {
                    holder.textUserStatus.setText("● Offline");
                }
            }
        }

        holder.itemView.setOnClickListener(v -> {
            Intent intent = new Intent(v.getContext(), ChatActivity.class);

            if (conversation.isGroup) {
                intent.putExtra("isGroup", true);
                intent.putExtra("groupId", conversation.groupId);
                intent.putExtra("userName", conversation.userName);
            } else {
                intent.putExtra("isGroup", false);
                intent.putExtra("userId", conversation.userId);
                intent.putExtra("userName", conversation.userName);
            }

            v.getContext().startActivity(intent);
        });
    }

    private void removeStatusListener(ConversationViewHolder holder) {
        if (holder.statusRef != null && holder.statusListener != null) {
            holder.statusRef.removeEventListener(holder.statusListener);
        }

        holder.statusRef = null;
        holder.statusListener = null;
    }

    @Override
    public void onViewRecycled(@NonNull ConversationViewHolder holder) {
        removeStatusListener(holder);
        super.onViewRecycled(holder);
    }

    @Override
    public int getItemCount() {
        return conversations.size();
    }

    static class ConversationViewHolder extends RecyclerView.ViewHolder {

        TextView textConversationName;
        TextView textLastMessage;
        TextView textUserStatus;

        DatabaseReference statusRef;
        ValueEventListener statusListener;

        ConversationViewHolder(@NonNull View itemView) {
            super(itemView);

            textConversationName =
                    itemView.findViewById(R.id.textConversationName);

            textLastMessage =
                    itemView.findViewById(R.id.textLastMessage);

            textUserStatus =
                    itemView.findViewById(R.id.textUserStatus);
        }
    }
}
