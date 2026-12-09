
package com.anirudh.myapplication;

import android.graphics.Color;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;

import java.util.ArrayList;
import java.util.List;

public class MessageAdapter
        extends RecyclerView.Adapter<MessageAdapter.MessageViewHolder> {

    private final List<ChatMessage> messages = new ArrayList<>();
    private final String currentUserId;

    public MessageAdapter(String currentUserId) {
        this.currentUserId = currentUserId;
    }

    public void setMessages(List<ChatMessage> newMessages) {
        messages.clear();
        messages.addAll(newMessages);
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public MessageViewHolder onCreateViewHolder(
            @NonNull ViewGroup parent, int viewType) {

        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_message, parent, false);

        return new MessageViewHolder(view);
    }

    @Override
    public void onBindViewHolder(
            @NonNull MessageViewHolder holder, int position) {

        ChatMessage message = messages.get(position);

        boolean isSent = currentUserId.equals(message.getSenderId());
        holder.leftSpacer.setVisibility(isSent ? View.VISIBLE : View.GONE);
        holder.rightSpacer.setVisibility(isSent ? View.GONE : View.VISIBLE);
        LinearLayout.LayoutParams spacerParams = new LinearLayout.LayoutParams(0, 1, 1f);
        holder.leftSpacer.setLayoutParams(spacerParams);
        holder.rightSpacer.setLayoutParams(new LinearLayout.LayoutParams(0, 1, 1f));

        LinearLayout.LayoutParams params = (LinearLayout.LayoutParams) holder.textMessage.getLayoutParams();

        if (isSent) {
            holder.textMessage.setBackgroundColor(
                    Color.rgb(187, 222, 251));
        } else {
            holder.textMessage.setBackgroundColor(Color.WHITE);
        }

        holder.textMessage.setLayoutParams(params);

        String messageType = message.getMessageType();
        boolean isImage = "image".equalsIgnoreCase(messageType)
                && message.getImageUrl() != null
                && !message.getImageUrl().isEmpty();

        if (isImage) {
            holder.textMessage.setVisibility(View.GONE);
            holder.imageMessage.setVisibility(View.VISIBLE);

            Glide.with(holder.imageMessage.getContext())
                    .load(message.getImageUrl())
                    .centerCrop()
                    .placeholder(android.R.drawable.ic_menu_gallery)
                    .error(android.R.drawable.ic_menu_report_image)
                    .into(holder.imageMessage);

            LinearLayout.LayoutParams imageParams =
                    (LinearLayout.LayoutParams)
                            holder.imageMessage.getLayoutParams();

            holder.imageMessage.setLayoutParams(imageParams);

        } else {
            holder.imageMessage.setVisibility(View.GONE);
            holder.textMessage.setVisibility(View.VISIBLE);
            holder.textMessage.setText(message.getMessage());
        }
    }

    @Override
    public int getItemCount() {
        return messages.size();
    }

    static class MessageViewHolder extends RecyclerView.ViewHolder {

        LinearLayout row;
        View leftSpacer;
        View rightSpacer;
        TextView textMessage;
        ImageView imageMessage;

        MessageViewHolder(@NonNull View itemView) {
            super(itemView);

            row = (LinearLayout) itemView;
            leftSpacer = itemView.findViewById(R.id.leftSpacer);
            rightSpacer = itemView.findViewById(R.id.rightSpacer);
            textMessage = itemView.findViewById(R.id.textMessage);
            imageMessage = itemView.findViewById(R.id.imageMessage);
        }
    }
}
