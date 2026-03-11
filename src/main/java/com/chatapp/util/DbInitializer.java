package com.chatapp.util;

import java.sql.Connection;
import java.sql.Statement;

public class DbInitializer {
    public static void initialize() {
        try (Connection conn = DBUtil.getConnection();
             Statement stmt = conn.createStatement()) {
            
            // Add default rooms
            stmt.execute("INSERT INTO chat_rooms (room_name, created_by) VALUES ('general', NULL) ON CONFLICT (room_name) DO NOTHING");
            stmt.execute("INSERT INTO chat_rooms (room_name, created_by) VALUES ('random', NULL) ON CONFLICT (room_name) DO NOTHING");
            stmt.execute("INSERT INTO chat_rooms (room_name, created_by) VALUES ('tech', NULL) ON CONFLICT (room_name) DO NOTHING");
            
            System.out.println("Default rooms initialized.");
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
