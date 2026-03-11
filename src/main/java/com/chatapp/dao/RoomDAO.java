package com.chatapp.dao;

import com.chatapp.models.ChatRoom;
import com.chatapp.util.DBUtil;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class RoomDAO {

    public List<ChatRoom> getAllRooms() {
        List<ChatRoom> rooms = new ArrayList<>();
        String query = "SELECT * FROM chat_rooms";
        try (Connection conn = DBUtil.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(query)) {
            
            while (rs.next()) {
                ChatRoom room = new ChatRoom();
                room.setId(rs.getInt("id"));
                room.setRoomName(rs.getString("room_name"));
                rooms.add(room);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return rooms;
    }

    public boolean createRoom(String roomName, int userId) {
        String query = "INSERT INTO chat_rooms (room_name, created_by) VALUES (?, ?)";
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement stmt = conn.prepareStatement(query)) {
            
            stmt.setString(1, roomName);
            stmt.setInt(2, userId);
            
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }
}
