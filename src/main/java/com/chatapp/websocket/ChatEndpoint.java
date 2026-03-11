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

@ServerEndpoint("/chat-endpoint/{userId}")
public class ChatEndpoint {
    private static final ConcurrentHashMap<Integer, Session> userSessionMap = new ConcurrentHashMap<>();
    private static final Gson gson = new Gson();
    private MessageDAO messageDAO = new MessageDAO();
    private PrivateMessageDAO privateMessageDAO = new PrivateMessageDAO();

    @OnOpen
    public void onOpen(Session session, @PathParam("userId") String userIdStr) {
        if (userIdStr != null) {
            int userId = Integer.parseInt(userIdStr);
            userSessionMap.put(userId, session);
            System.out.println("User " + userId + " connected: " + session.getId());
        }
    }

    @OnMessage
    public void onMessage(String messageJson, Session session) throws IOException {
        Message msg = gson.fromJson(messageJson, Message.class);

        if ("ROOM".equals(msg.getType())) {
            if (messageDAO.saveMessage(msg)) {
                broadcast(gson.toJson(msg));
            }
        } else if ("PRIVATE".equals(msg.getType())) {
            // Save private message to the database
            PrivateMessage pm = new PrivateMessage();
            pm.setSenderId(msg.getUserId());
            pm.setReceiverId(msg.getReceiverId());
            pm.setMessage(msg.getMessage());
            privateMessageDAO.savePrivateMessage(pm);

            // Send to receiver if online
            Session receiverSession = userSessionMap.get(msg.getReceiverId());
            if (receiverSession != null && receiverSession.isOpen()) {
                receiverSession.getBasicRemote().sendText(gson.toJson(msg));
            }
            // Echo back to sender
            session.getBasicRemote().sendText(gson.toJson(msg));
        }
    }

    private void broadcast(String message) {
        for (Session s : userSessionMap.values()) {
            try {
                if (s.isOpen()) s.getBasicRemote().sendText(message);
            } catch (IOException e) { e.printStackTrace(); }
        }
    }

    @OnClose
    public void onClose(Session session) {
        userSessionMap.values().remove(session);
        System.out.println("Session closed: " + session.getId());
    }

    @OnError
    public void onError(Session session, Throwable throwable) {
        throwable.printStackTrace();
    }
}
