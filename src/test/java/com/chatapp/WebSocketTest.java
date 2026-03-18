package com.chatapp;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.WebSocket;
import java.util.concurrent.CompletionStage;
import java.util.concurrent.CountDownLatch;

public class WebSocketTest {
    public static void main(String[] args) throws Exception {
        CountDownLatch latch = new CountDownLatch(1);

        WebSocket.Listener listener = new WebSocket.Listener() {
            @Override
            public void onOpen(WebSocket webSocket) {
                System.out.println("[TestClient] Connected to server!");
                String payload = "{\"type\":\"ROOM\",\"roomId\":1,\"userId\":\"1\",\"receiverId\":null,\"username\":\"david\",\"message\":\"Test message from Java Client\",\"timestamp\":\"2026-03-18T14:14:02.327Z\"}";
                System.out.println("[TestClient] Sending: " + payload);
                webSocket.sendText(payload, true);
                WebSocket.Listener.super.onOpen(webSocket);
            }

            @Override
            public CompletionStage<?> onText(WebSocket webSocket, CharSequence data, boolean last) {
                System.out.println("[TestClient] Received from server: " + data);
                latch.countDown();
                return WebSocket.Listener.super.onText(webSocket, data, last);
            }
            
            @Override
            public CompletionStage<?> onClose(WebSocket webSocket, int statusCode, String reason) {
                System.out.println("[TestClient] Closed: " + reason);
                latch.countDown();
                return null;
            }
        };

        HttpClient client = HttpClient.newHttpClient();
        WebSocket ws = client.newWebSocketBuilder()
            .buildAsync(URI.create("ws://localhost:8082/ChatApp/chat-endpoint/1"), listener)
            .join();

        latch.await();
        ws.sendClose(WebSocket.NORMAL_CLOSURE, "Done").join();
    }
}
