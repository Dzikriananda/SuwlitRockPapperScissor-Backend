package com.dzikriananda.multimatic_backend.config;

import org.springframework.http.server.ServerHttpRequest;
import org.springframework.web.socket.WebSocketHandler;
import org.springframework.web.socket.server.support.DefaultHandshakeHandler;

import java.security.Principal;
import java.util.Map;
import java.util.UUID;
public class CustomHandshakeHandler extends DefaultHandshakeHandler {
    @Override
    protected Principal determineUser(ServerHttpRequest request,
                                      WebSocketHandler wsHandler,
                                      Map<String, Object> attributes) {
        String query = request.getURI().getQuery(); // e.g. userId=abc123
        String userId = UUID.randomUUID().toString(); // fallback

        if (query != null && query.startsWith("userId=")) {
            userId = query.substring(7); // crude but works
        }
        String finalUserId = userId;
        return () -> finalUserId;
    }
}

