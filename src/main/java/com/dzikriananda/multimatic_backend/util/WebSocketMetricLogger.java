package com.dzikriananda.multimatic_backend.util;

import com.dzikriananda.multimatic_backend.service.BroadcastEventService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.messaging.Message;
import org.springframework.messaging.MessageChannel;
import org.springframework.messaging.simp.stomp.StompCommand;
import org.springframework.messaging.simp.stomp.StompHeaderAccessor;
import org.springframework.messaging.support.ChannelInterceptor;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Mono;

import java.util.Collections;
import java.util.HashSet;
import java.util.Set;

@Component
public class WebSocketMetricLogger implements ChannelInterceptor {
    private final Set<String> connectedSessionIds;

    @Autowired
    BroadcastEventService reactiveClass;

    public WebSocketMetricLogger() {
        this.connectedSessionIds = Collections.synchronizedSet(new HashSet<>());
    }

    @Override
    public Message<?> preSend(Message<?> message, MessageChannel channel) {
        var accessor = StompHeaderAccessor.wrap(message);
        var command = accessor.getCommand();
        var sessionId = accessor.getSessionId();

        if (command == null || sessionId == null) {
            return message;
        }

        if (command == StompCommand.CONNECT) {
            System.out.println("sessionID connected: "+sessionId);
            connectedSessionIds.add(sessionId);
        } else if (command == StompCommand.DISCONNECT) {
            System.out.println("sessionID disconnected: "+sessionId);
            reactiveClass.broadcast(sessionId);

            connectedSessionIds.remove(sessionId);
        }
        return message;
    }

    public boolean isUserIdExist(String userId) {
        return connectedSessionIds.contains(userId);
    }
}