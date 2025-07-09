package com.dzikriananda.suwlitrockpaperscissors.controller;


import com.dzikriananda.suwlitrockpaperscissors.model.game.*;
import com.dzikriananda.suwlitrockpaperscissors.service.BroadcastEventService;
import com.dzikriananda.suwlitrockpaperscissors.service.GameService;
import jakarta.annotation.PostConstruct;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.handler.annotation.SendTo;
import org.springframework.messaging.simp.SimpMessageHeaderAccessor;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Controller;

import java.security.Principal;
import java.util.List;

@Controller
public class WebSocketController {

    @Autowired
    GameService gameService;

    @Autowired
    BroadcastEventService eventService;

    @Autowired
    private SimpMessagingTemplate messagingTemplate;

    @PostConstruct
    public void initBroadcast() {
        eventService.getGamePlayResultListener()
                .onErrorContinue((throwable, value) -> {
                    System.err.println("Error while handling finished Game " + value);
                    throwable.printStackTrace();
                }).
                subscribe(result-> {
                            try{
                                sentEventToUsers(result.getUserIds(),result.getGameStatus());
                            } catch (Exception e) {
                                System.err.println("Error while handling finished Game at controller");
                                e.printStackTrace();
                            }
                        }
                );

    }

    public void sentEventToUsers(List<String> userIdList,GameStatus gameStatus) {
        userIdList.forEach(
                userId -> {
                    System.out.println("Sending to user : "+ userId);
                    messagingTemplate.convertAndSendToUser(userId, "/room/game-status", gameStatus);
                }
        );

    }

    @MessageMapping("/room")
//    @SendTo("/topic/room")
    public void game(MoveRequest moveRequest) {
        gameService.insertMove(moveRequest);
    }


    @MessageMapping("/join-room")
    public void joinRoom(JoinRoomRequest message, SimpMessageHeaderAccessor headerAccessor) throws Exception {
        String sessionId = headerAccessor.getSessionId();
        GameStartingRequest response = gameService.joinRoom(message, sessionId);
        response.getUserId().forEach(userId -> {
            messagingTemplate.convertAndSendToUser(userId, "/queue/game-status", response);
        });
    }
}