package com.productiveflow.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.productiveflow.dto.TaskResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.socket.TextMessage;
import org.springframework.web.socket.WebSocketSession;

import java.io.IOException;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class WebSocketService {

    private final Map<String, WebSocketSession> userSessions = new ConcurrentHashMap<>();
    private final ObjectMapper objectMapper = new ObjectMapper();

    // Register a user session
    public void addUserSession(String userId, WebSocketSession session) {
        userSessions.put(userId, session);
    }

    // Remove a user session
    public void removeUserSession(String userId) {
        userSessions.remove(userId);
    }

    // Send task update to a specific user
    public void sendTaskUpdate(String userId, String eventType, TaskResponse task) {
        WebSocketSession session = userSessions.get(userId);
        if (session != null && session.isOpen()) {
            try {
                Map<String, Object> message = new HashMap<>();
                message.put("type", eventType);
                message.put("data", task);
                message.put("timestamp", System.currentTimeMillis());

                String jsonMessage = objectMapper.writeValueAsString(message);
                session.sendMessage(new TextMessage(jsonMessage));
            } catch (IOException e) {
                // Log error and remove invalid session
                System.err.println("Error sending WebSocket message to user " + userId + ": " + e.getMessage());
                userSessions.remove(userId);
            }
        }
    }

    // Send notification to a specific user
    public void sendNotification(String userId, String message, String type) {
        WebSocketSession session = userSessions.get(userId);
        if (session != null && session.isOpen()) {
            try {
                Map<String, Object> notification = new HashMap<>();
                notification.put("type", "NOTIFICATION");
                notification.put("message", message);
                notification.put("notificationType", type);
                notification.put("timestamp", System.currentTimeMillis());

                String jsonMessage = objectMapper.writeValueAsString(notification);
                session.sendMessage(new TextMessage(jsonMessage));
            } catch (IOException e) {
                System.err.println("Error sending notification to user " + userId + ": " + e.getMessage());
                userSessions.remove(userId);
            }
        }
    }

    // Broadcast message to all connected users (admin feature)
    public void broadcastMessage(String message, String type) {
        Map<String, Object> broadcast = new HashMap<>();
        broadcast.put("type", "BROADCAST");
        broadcast.put("message", message);
        broadcast.put("broadcastType", type);
        broadcast.put("timestamp", System.currentTimeMillis());

        try {
            String jsonMessage = objectMapper.writeValueAsString(broadcast);
            userSessions.values().forEach(session -> {
                if (session.isOpen()) {
                    try {
                        session.sendMessage(new TextMessage(jsonMessage));
                    } catch (IOException e) {
                        System.err.println("Error broadcasting message: " + e.getMessage());
                    }
                }
            });
        } catch (IOException e) {
            System.err.println("Error creating broadcast message: " + e.getMessage());
        }
    }

    // Get active user count
    public int getActiveUserCount() {
        return userSessions.size();
    }

    // Check if user is online
    public boolean isUserOnline(String userId) {
        WebSocketSession session = userSessions.get(userId);
        return session != null && session.isOpen();
    }
}
