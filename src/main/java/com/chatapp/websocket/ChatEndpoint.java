package com.chatapp.websocket;

import com.chatapp.dao.MessageDAO;
import com.chatapp.dao.PrivateMessageDAO;
import com.chatapp.models.Message;
import com.chatapp.models.PrivateMessage;
import com.google.gson.Gson;
import jakarta.websocket.*;
import jakarta.websocket.server.ServerEndpoint;
import jakarta.websocket.server.PathParam;

import java.io.IOException;
import java.util.concurrent.ConcurrentHashMap;
import jakarta.websocket.Session;
import com.google.gson.GsonBuilder;
import com.google.gson.TypeAdapter;
import com.google.gson.stream.JsonReader;
import com.google.gson.stream.JsonWriter;
import java.sql.Timestamp;
import java.time.Instant;
import java.util.Set;
import java.util.concurrent.CopyOnWriteArraySet;
import com.google.gson.JsonObject;

@ServerEndpoint("/chat-endpoint/{userId}")
public class ChatEndpoint {
    private static final ConcurrentHashMap<Integer, Set<Session>> userSessionMap = new ConcurrentHashMap<>();
    private static final Gson gson = new GsonBuilder()
        .registerTypeAdapter(Timestamp.class, new TypeAdapter<Timestamp>() {
            @Override
            public void write(JsonWriter out, Timestamp value) throws IOException {
                if (value == null) {
                    out.nullValue();
                } else {
                    out.value(value.toInstant().toString());
                }
            }
            @Override
            public Timestamp read(JsonReader in) throws IOException {
                if (in.peek() == null) {
                    return null;
                }
                return Timestamp.from(Instant.parse(in.nextString()));
            }
        }.nullSafe())
        .create();
    private MessageDAO messageDAO = new MessageDAO();
    private PrivateMessageDAO privateMessageDAO = new PrivateMessageDAO();

    @OnOpen
    public void onOpen(Session session, @PathParam("userId") String userIdStr) {
        if (userIdStr != null) {
            session.setMaxIdleTimeout(36000000L); // 10 hours in milliseconds
            int userId = Integer.parseInt(userIdStr);
            userSessionMap.computeIfAbsent(userId, k -> new CopyOnWriteArraySet<>()).add(session);
            System.out.println("[WebSocket] User " + userId + " connected. Session ID: " + session.getId());
        } else {
            System.out.println("[WebSocket] Connection attempt without userId");
        }
    }

    @OnMessage
    public void onMessage(String messageJson, Session session) throws IOException {
        System.out.println("[WebSocket] Received: " + messageJson);
        
        // Heartbeat support
        if ("ping".equalsIgnoreCase(messageJson)) {
            try { session.getBasicRemote().sendText("pong"); } catch (Exception e) {}
            return;
        }

        try {
            Message msg = gson.fromJson(messageJson, Message.class);
            if (msg == null) return;
            System.out.println("[WebSocket] Processing " + msg.getType() + " from " + msg.getUserId());

            if ("ROOM".equals(msg.getType())) {
                if (messageDAO.saveMessage(msg)) {
                    broadcast(gson.toJson(msg));
                }
            } else if ("PRIVATE".equals(msg.getType())) {
                PrivateMessage pm = new PrivateMessage();
                pm.setSenderId(msg.getUserId());
                pm.setReceiverId(msg.getReceiverId());
                pm.setSenderName(msg.getUsername());
                pm.setMessage(msg.getMessage());
                pm.setTimestamp(new Timestamp(System.currentTimeMillis()));
                
                if (privateMessageDAO.savePrivateMessage(pm)) {
                    // Standardize message for frontend (add 'type')
                    JsonObject jsonMsg = gson.toJsonTree(pm).getAsJsonObject();
                    jsonMsg.addProperty("type", "PRIVATE");
                    String responseJson = gson.toJson(jsonMsg);
                    
                    sendPrivate(pm, responseJson);
                }
            }
        } catch (Exception e) {
            System.err.println("[WebSocket] Error in onMessage: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private void broadcast(String message) {
        for (Set<Session> sessions : userSessionMap.values()) {
            for (Session s : sessions) {
                if (s.isOpen()) {
                    try { s.getBasicRemote().sendText(message); } catch (IOException e) {}
                }
            }
        }
    }

    private void sendPrivate(PrivateMessage pm, String jsonResponse) {
        Set<Session> senderSessions = userSessionMap.get(pm.getSenderId());
        Set<Session> receiverSessions = userSessionMap.get(pm.getReceiverId());

        if (senderSessions != null) {
            for (Session s : senderSessions) {
                if (s.isOpen()) try { s.getBasicRemote().sendText(jsonResponse); } catch (IOException e) {}
            }
        }
        if (receiverSessions != null && pm.getSenderId() != pm.getReceiverId()) {
            for (Session s : receiverSessions) {
                if (s.isOpen()) try { s.getBasicRemote().sendText(jsonResponse); } catch (IOException e) {}
            }
        }
    }

    @OnClose
    public void onClose(Session session, @PathParam("userId") String userIdStr) {
        if (userIdStr != null) {
            int userId = Integer.parseInt(userIdStr);
            Set<Session> sessions = userSessionMap.get(userId);
            if (sessions != null) {
                sessions.remove(session);
                if (sessions.isEmpty()) userSessionMap.remove(userId);
            }
        }
        System.out.println("[WebSocket] Session closed: " + session.getId());
    }

    @OnError
    public void onError(Session session, Throwable throwable) {
        System.err.println("[WebSocket] Error on session " + (session != null ? session.getId() : "null") + ": " + throwable.getMessage());
        throwable.printStackTrace();
    }
}
