package com.example.aichatbot.model;

import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "messages")
public class Message {
    @PrimaryKey(autoGenerate = true)
    private long id;
    private String content;
    private boolean isUser;
    private long timestamp;
    private boolean isFavorite;

    public Message() {
        this.timestamp = System.currentTimeMillis();
        this.isFavorite = false;
    }

    public Message(String content, boolean isUser) {
        this.content = content;
        this.isUser = isUser;
        this.timestamp = System.currentTimeMillis();
        this.isFavorite = false;
    }

    public Message(String content, boolean isUser, long timestamp, boolean isFavorite) {
        this.content = content;
        this.isUser = isUser;
        this.timestamp = timestamp;
        this.isFavorite = isFavorite;
    }

    public long getId() { return id; }
    public void setId(long id) { this.id = id; }

    public String getContent() { return content; }
    public void setContent(String content) { this.content = content; }

    public boolean isUser() { return isUser; }
    public void setUser(boolean user) { isUser = user; }

    public long getTimestamp() { return timestamp; }
    public void setTimestamp(long timestamp) { this.timestamp = timestamp; }

    public boolean isFavorite() { return isFavorite; }
    public void setFavorite(boolean favorite) { isFavorite = favorite; }
}
