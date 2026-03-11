package com.chatapp.models;

import java.sql.Timestamp;

public class ChatRoom {
    private int id;
    private String roomName;
    private int createdBy;
    private Timestamp createdAt;

    public ChatRoom() {}

    public ChatRoom(int id, String roomName) {
        this.id = id;
        this.roomName = roomName;
    }

    // Getters and Setters
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getRoomName() { return roomName; }
    public void setRoomName(String roomName) { this.roomName = roomName; }

    public int getCreatedBy() { return createdBy; }
    public void setCreatedBy(int createdBy) { this.createdBy = createdBy; }

    public Timestamp getCreatedAt() { return createdAt; }
    public void setCreatedAt(Timestamp createdAt) { this.createdAt = createdAt; }
}
