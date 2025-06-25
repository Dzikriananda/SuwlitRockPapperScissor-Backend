package com.dzikriananda.multimatic_backend.controller;


import com.dzikriananda.multimatic_backend.model.game.*;
import com.dzikriananda.multimatic_backend.service.BroadcastEventService;
import com.dzikriananda.multimatic_backend.service.GameService;
import jakarta.annotation.PostConstruct;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.handler.annotation.SendTo;
import org.springframework.messaging.simp.SimpMessageHeaderAccessor;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Controller;

import java.security.Principal;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Controller
public class WebSocketController {

    @Autowired
    GameService gameService;

    @Autowired
    private SimpMessagingTemplate messagingTemplate;

    @MessageMapping("/room")
    @SendTo("/topic/room")
    public void game(MoveRequest moveRequest) {
        gameService.insertMove(moveRequest);
    }


    @MessageMapping("/join-room")
    public void joinRoom(JoinRoomRequest message, SimpMessageHeaderAccessor headerAccessor, Principal principal) throws Exception {
        System.out.println("join room : "+principal.getName());
        String sessionId = headerAccessor.getSessionId();
        GameStartingRequest response = gameService.joinRoom(message, sessionId);
        response.getUserId().forEach(userId -> {
            messagingTemplate.convertAndSendToUser(userId, "/queue/game-status", response);
        });
    }
}