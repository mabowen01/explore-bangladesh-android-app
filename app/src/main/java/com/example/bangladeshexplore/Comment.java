package com.example.bangladeshexplore;

public class Comment {

    private String text;
    private String userId;
    private long createdAt;

    // Empty constructor needed for Firestore
    public Comment() {}

    public Comment(String text, String userId, long createdAt) {
        this.text = text;
        this.userId = userId;
        this.createdAt = createdAt;
    }

    public String getText() {
        return text;
    }

    public String getUserId() {
        return userId;
    }

    public long getCreatedAt() {
        return createdAt;
    }
}