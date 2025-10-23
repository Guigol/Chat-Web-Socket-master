package com.example.demo;

import org.springframework.web.socket.*;
import org.springframework.web.socket.handler.TextWebSocketHandler;

import java.net.URI;
import java.time.Instant;
import java.util.*;
import java.util.concurrent.CopyOnWriteArraySet;

import tools.jackson.databind.ObjectMapper;

public class ChatHandler extends TextWebSocketHandler {

    private final boolean useSessionCookie;
    private static final Set<WebSocketSession> sessions = new CopyOnWriteArraySet<>();
    private static final ObjectMapper mapper = new ObjectMapper();
    private final Map<WebSocketSession, String> usernames = new HashMap<>();
    private static final String SECRET_TOKEN = "SECRET_TOKEN_123";

    public ChatHandler(boolean useSessionCookie) {
        this.useSessionCookie = useSessionCookie;
    }

    @Override
    public void afterConnectionEstablished(WebSocketSession session) throws Exception {
        String username;

        if (useSessionCookie) {
            username = (String) session.getAttributes().get("username");
        } else {
            URI uri = session.getUri();
            String query = uri != null ? uri.getQuery() : null;
            Map<String, String> params = parseQuery(query);
            username = params.get("username");
            String token = params.get("token");

            if (!SECRET_TOKEN.equals(token) || username == null) {
                session.close(CloseStatus.POLICY_VIOLATION);
                return;
            }
        }

        sessions.add(session);
        usernames.put(session, username);
        sendUserJoined(username);
    }

    @Override
    protected void handleTextMessage(WebSocketSession session, TextMessage message) throws Exception {
        Map<String, Object> data = mapper.readValue(message.getPayload(), Map.class);
        String type = (String) data.get("type");

        if ("message".equals(type)) {
            String username = usernames.get(session);
            Map<String, Object> broadcastData = new HashMap<>();
            broadcastData.put("type", "message");
            broadcastData.put("username", username);
            broadcastData.put("text", data.get("text"));
            broadcastData.put("timestamp", Instant.now().toString());
            broadcast(mapper.writeValueAsString(broadcastData));
        }
    }

    @Override
    public void afterConnectionClosed(WebSocketSession session, CloseStatus status) throws Exception {
        sessions.remove(session);
        String username = usernames.remove(session);
        if (username != null) sendUserLeft(username);
    }

    private void sendUserJoined(String username) throws Exception {
        Map<String, Object> msg = new HashMap<>();
        msg.put("type", "user_joined");
        msg.put("username", username);
        msg.put("timestamp", Instant.now().toString());
        broadcast(mapper.writeValueAsString(msg));
    }

    private void sendUserLeft(String username) throws Exception {
        Map<String, Object> msg = new HashMap<>();
        msg.put("type", "user_left");
        msg.put("username", username);
        msg.put("timestamp", Instant.now().toString());
        broadcast(mapper.writeValueAsString(msg));
    }

    private void broadcast(String message) throws Exception {
        for (WebSocketSession session : sessions) {
            if (session.isOpen()) session.sendMessage(new TextMessage(message));
        }
    }

    private Map<String, String> parseQuery(String query) {
        Map<String, String> params = new HashMap<>();
        if (query != null) {
            for (String param : query.split("&")) {
                String[] pair = param.split("=", 2);
                if (pair.length == 2) params.put(pair[0], pair[1]);
            }
        }
        return params;
    }
}
