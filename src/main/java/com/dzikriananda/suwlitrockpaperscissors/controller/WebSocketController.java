package com.dzikriananda.suwlitrockpaperscissors.controller;


import com.dzikriananda.suwlitrockpaperscissors.model.game.*;
import com.dzikriananda.suwlitrockpaperscissors.service.GameService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.handler.annotation.SendTo;
import org.springframework.messaging.simp.SimpMessageHeaderAccessor;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Controller;

import java.security.Principal;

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
        String sessionId = headerAccessor.getSessionId();
        GameStartingRequest response = gameService.joinRoom(message, sessionId);
        response.getUserId().forEach(userId -> {
            messagingTemplate.convertAndSendToUser(userId, "/queue/game-status", response);
        });
    }
}