package com.dzikriananda.multimatic_backend.service;


import com.dzikriananda.multimatic_backend.model.game.*;
import jakarta.annotation.PostConstruct;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class GameService {
    Map<String, Room> roomList = new ConcurrentHashMap<>();


    Map<String, OnlineUser> onlineUsers = new ConcurrentHashMap<>();


    @Autowired
    BroadcastEventService reactiveClass;

    @PostConstruct
    public void init() {
       listenForDisconnectedUser();
       listenForFinishedGame();
    }

    public void listenForDisconnectedUser() {
        reactiveClass.getDisconnectedSessionIdListener().subscribe(disconnectSessionId -> {
            OnlineUser disconnectedUser = onlineUsers.get(disconnectSessionId);
            Room room = roomList.get(disconnectedUser.getRoomId());
            if(room != null){
                room.disconnectPlayer(disconnectedUser.getUserId());
            }
            if(room.getOnlinePlayers() == 0){
                finishRoomPrematurely(room.getId());
            }
        });
    }

    public void finishRoomPrematurely(String roomId) {
        System.out.println("Because of all players has been disconnected, Deleting Game at room : "+roomId);
        roomList.remove(roomId);
    }

    public void listenForFinishedGame() {
        reactiveClass.getFinishedRoomListener().subscribe(finishedRoomId -> {
            System.out.println("Game Finished at room " + finishedRoomId);
            addUsersScoreToDb(finishedRoomId);
            roomList.remove(finishedRoomId);
        });
    }

    public void addUsersScoreToDb(String roomId) {
        List<GameResult> usersResult = roomList.get(roomId).getUsersGameResult();
        usersResult.forEach(gameResult -> {
            System.out.println("user : " + gameResult.getUserId() + " Score : " + gameResult.getScore());
        });
        /*
            TODO ADD USERS SCORE AFTER FINISHED GAME TO THE DB
        */
    }

    public void insertMove(MoveRequest moveRequest) {
        Room room = roomList.get(moveRequest.getRoomId());
        room.move(moveRequest);
    }

    public GameStatus getRoomState(String userId, String roomId) {
        Room room = roomList.get(roomId);
        GameStatus roomState = new GameStatus(room.getPlayersScore(),room.getPlayersRoundScore(),room.getPlayerMove(userId));
        return roomState;
    }

    public GameStartingRequest joinRoom(JoinRoomRequest message, String sessionId) {

        OnlineUser user = new OnlineUser(message.getUserId(),sessionId,message.getRoomId());
        onlineUsers.put(sessionId,user);

        roomList.computeIfAbsent(message.getRoomId(), id -> {
            Room newRoom = new Room(reactiveClass);
            newRoom.setOnlinePlayers(0);
            newRoom.setId(id);
            return newRoom;
        });

        Room room = roomList.get(message.getRoomId());
        if(room.getOnlinePlayers() < 2){
            room.addPlayer(message.getUserId());
            if(room.getOnlinePlayers() == 2){
                if(room.isGameStarted()) {

                } else {
                    System.out.println("Game for Room " + room.getId() + " Is Started");
                    return new GameStartingRequest(true,room.getOnlinePlayersId());
                }
            }
        }
        List<String> emptyUserId = new ArrayList<>();
        return new GameStartingRequest(false,emptyUserId);
    }
}

