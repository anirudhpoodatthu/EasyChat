package com.anirudh.myapplication;

public class ChatMessage {

    private String senderId;
    private String receiverId;
    private String message;
    private long timestamp;

    // New fields for multimedia messages
    private String messageType;
    private String imageUrl;

    // Required for Firebase Firestore
    public ChatMessage() {
    }

    public ChatMessage(String senderId, String receiverId,
                       String message, long timestamp) {
        this.senderId = senderId;
        this.receiverId = receiverId;
        this.message = message;
        this.timestamp = timestamp;
        this.messageType = "text";
        this.imageUrl = null;
    }

    public String getSenderId() {
        return senderId;
    }

    public String getReceiverId() {
        return receiverId;
    }

    public String getMessage() {
        return message;
    }

    public long getTimestamp() {
        return timestamp;
    }

    public String getMessageType() {
        return messageType;
    }

    public String getImageUrl() {
        return imageUrl;
    }

    public void setSenderId(String senderId) {
        this.senderId = senderId;
    }

    public void setReceiverId(String receiverId) {
        this.receiverId = receiverId;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public void setTimestamp(long timestamp) {
        this.timestamp = timestamp;
    }

    public void setMessageType(String messageType) {
        this.messageType = messageType;
    }

    public void setImageUrl(String imageUrl) {
        this.imageUrl = imageUrl;
    }
}
