package com.chatapp;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.TypeAdapter;
import com.google.gson.stream.JsonReader;
import com.google.gson.stream.JsonWriter;
import com.chatapp.models.Message;
import java.io.IOException;
import java.sql.Timestamp;
import java.time.Instant;

public class GsonTest {
    public static void main(String[] args) {
        try {
            Gson gson = new GsonBuilder()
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

            String jsonPayload = "{\"type\":\"ROOM\",\"roomId\":1,\"userId\":\"1\",\"receiverId\":null,\"username\":\"david\",\"message\":\"test\",\"timestamp\":\"2026-03-18T14:14:02.327Z\"}";
            System.out.println("Input JSON: " + jsonPayload);
            
            Message msg = gson.fromJson(jsonPayload, Message.class);
            
            System.out.println("Deserialized type: " + msg.getType());
            System.out.println("Deserialized roomId: " + msg.getRoomId());
            System.out.println("Deserialized userId: " + msg.getUserId());
            System.out.println("Deserialized message: " + msg.getMessage());
            System.out.println("Deserialized timestamp: " + msg.getTimestamp());
            
            String outJson = gson.toJson(msg);
            System.out.println("Output JSON: " + outJson);

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
