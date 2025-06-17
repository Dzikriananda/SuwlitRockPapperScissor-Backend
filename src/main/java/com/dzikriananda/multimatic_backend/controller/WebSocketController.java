package com.dzikriananda.multimatic_backend.controller;


import com.dzikriananda.multimatic_backend.model.game.GameStartingRequest;
import com.dzikriananda.multimatic_backend.model.game.JoinRoomRequest;
import com.dzikriananda.multimatic_backend.model.game.MoveRequest;
import com.dzikriananda.multimatic_backend.model.game.Room;
import com.dzikriananda.multimatic_backend.service.BroadcastEventService;
import jakarta.annotation.PostConstruct;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.handler.annotation.SendTo;
import org.springframework.messaging.simp.SimpMessageHeaderAccessor;
import org.springframework.stereotype.Controller;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Controller
public class WebSocketController {

    List<Room> roomList = new ArrayList<>();
    List<String> onlineRoomId = new ArrayList<>();

    Map<String, String> onlineSessionIdUserIdMapList = new HashMap<>();

    @Autowired
    BroadcastEventService reactiveClass;

    @MessageMapping("/room")
    @SendTo("/topic/room")
    public void game(MoveRequest moveRequest) {
        roomList.forEach(room -> {
            if (room.getId().equals(moveRequest.getRoomId())) {
                room.move(moveRequest);
            }
        });

    }

    @PostConstruct
    public void init() {
        reactiveClass.getDisconnectedSessionIdListener().subscribe(disconnectSessionId -> {
            onlineSessionIdUserIdMapList.forEach((sessionId, userId) -> {
                if (sessionId.equals(disconnectSessionId)) {
                    roomList.forEach(room -> {
                        List<String> onlinePlayersId = room.getOnlinePlayersId();
                        if (onlinePlayersId.contains(userId)) {
                            System.out.println("USER with SessionID " + sessionId + "and USERID " + userId + "At Room " + room.getId() + " Has Been Disconnected");
                        }
                    });
                }
            });
        });
    }

    @MessageMapping("/join-room")
    @SendTo("/topic/game-starting-status")
    public GameStartingRequest joinRoom(JoinRoomRequest message, SimpMessageHeaderAccessor headerAccessor) throws Exception {

        String sessionId = headerAccessor.getSessionId();
        onlineSessionIdUserIdMapList.put(sessionId, message.getUserId());


        if (!onlineRoomId.contains(message.getRoomId())) {
            onlineRoomId.add(message.getRoomId());
            Room room = new Room();
            room.setOnlinePlayers(0);
            room.setId(message.getRoomId());
            roomList.add(room);
        }

        System.out.println(message.getRoomId());

        if (onlineRoomId.contains(message.getRoomId())) {
            System.out.println("room existed");
            for (Room room : roomList) {
                if (room.getId().equals(message.getRoomId())) {
                    if (room.getOnlinePlayers() < 2) {
                        room.addPlayer(message.getUserId());
                        if (room.getOnlinePlayers() == 2) {
                           if(room.isGameStarted()){
                               //TO DO
                            } else {
                               System.out.println("Game for Room " + room.getId() + " Is Started");
                               return new GameStartingRequest(true);
                           }
                        }
                    }
                }
            }
        }
        return new GameStartingRequest(false);
    }

}