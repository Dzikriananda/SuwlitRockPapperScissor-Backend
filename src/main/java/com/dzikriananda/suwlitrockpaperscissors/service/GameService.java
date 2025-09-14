package com.dzikriananda.suwlitrockpaperscissors.service;


import com.dzikriananda.suwlitrockpaperscissors.dto.MatchHistoryDTO;
import com.dzikriananda.suwlitrockpaperscissors.enums.GameMode;
import com.dzikriananda.suwlitrockpaperscissors.interfaces.AuthService;
import com.dzikriananda.suwlitrockpaperscissors.model.database_model.LeaderboardItem;
import com.dzikriananda.suwlitrockpaperscissors.model.database_model.MatchHistory;
import com.dzikriananda.suwlitrockpaperscissors.model.game.*;
import com.dzikriananda.suwlitrockpaperscissors.repository.LeaderboardRepository;
import com.dzikriananda.suwlitrockpaperscissors.repository.MatchHistoryRepository;
import com.dzikriananda.suwlitrockpaperscissors.util.StringHelper;
import jakarta.annotation.PostConstruct;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class GameService {
    Map<String, Room> roomList = new ConcurrentHashMap<>();



    //Key is Session ID, not UserId
    Map<String, OnlineUser> onlineUsers = new ConcurrentHashMap<>();


    @Autowired
    BroadcastEventService reactiveClass;

    @Autowired
    RedisService redisService;

    @Autowired
    private StringHelper stringHelper;

    @Autowired
    AuthService authService;

    @Autowired
    MatchHistoryRepository matchHistoryRepository;




    @PostConstruct
    public void init() {
       listenForDisconnectedUser();
       listenForFinishedGame();
       listenForFinishedMove();
    }



    public void listenForDisconnectedUser() {
        reactiveClass.getDisconnectedSessionIdListener()
            .onErrorContinue((throwable, value) -> {
                System.err.println("Error while handling disconnected user sessionID: " + value);
                throwable.printStackTrace();
            })
            .subscribe(disconnectSessionId -> {
            System.out.println("Broadcast for disconnected User received : "+ disconnectSessionId);
            try {
                OnlineUser disconnectedUser = onlineUsers.get(disconnectSessionId);
                if (disconnectedUser == null) {
                    System.out.println("Disconnect ignored: already disconnected = " + disconnectSessionId);
                    return;
                }

                Room room = roomList.get(disconnectedUser.getRoomId());
                if (room == null) {
                    System.out.println("Disconnect ignored: No room found for sessionId = " + disconnectSessionId);
                    return;
                }

                if (!room.isUserOnline(disconnectedUser.getUserId())) {
                    System.out.println("Disconnect ignored: User already disconnected. sessionId = " + disconnectSessionId);
                    return;
                }

                // Actual disconnection
                room.disconnectPlayer(disconnectedUser.getUserId());
                System.out.println("User disconnected from room " + room.getId() + ". Remaining players: " + room.getOnlinePlayers());

                if (room.getOnlinePlayers() == 0) {
                    finishRoomPrematurely(room.getId());
                }
                if(room.getGameMode() == GameMode.VSBOT) {
                    if (room.getOnlinePlayers() == 1) {
                        finishRoomPrematurely(room.getId());
                    }
                }

            } catch (Exception e) {
                System.err.println("Error handling disconnect for sessionId = " + disconnectSessionId);
                e.printStackTrace();
            }

        });
    }

    public void finishRoomPrematurely(String roomId) {
        System.out.println("Because of all players has been disconnected, Deleting Game at room : "+roomId);
        redisService.deleteSetData("online_rooms",roomId);
        roomList.remove(roomId);
    }

    public void listenForFinishedGame() {
        reactiveClass.getFinishedRoomListener()
                .onErrorContinue((throwable, value) -> {
                    System.err.println("Error while handling finished Game " + value);
                    throwable.printStackTrace();
                }).
                subscribe(finishedRoomId -> {
                    try{
                        System.out.println("Game Finished at room " + finishedRoomId);
                        redisService.deleteSetData("online_rooms",finishedRoomId);
                        addUsersScoreToDb(finishedRoomId);
                        roomList.remove(finishedRoomId);
                    } catch (Exception e) {
                        System.err.println("Error while handling finished Game " + finishedRoomId);
                        e.printStackTrace();
                    }
                }
        );
    }

    public void listenForFinishedMove() {
        reactiveClass.getGameResultRoomIdListener()
                .onErrorContinue((throwable, value) -> {
                    System.err.println("Error while handling finished Move" + value);
                    throwable.printStackTrace();
                }).
                subscribe(finishedMoveRoomId -> {
                            try{
                                GameStatus result = getRoomState(null,finishedMoveRoomId);
                                List<String> userIds = roomList.get(finishedMoveRoomId).getOnlinePlayersId();
                                GameStatusWrapperForBroadcast broadcastData = new GameStatusWrapperForBroadcast(result,userIds);
                                reactiveClass.broadcastGamePlayResult(broadcastData);
                            } catch (Exception e) {
                                System.err.println("Error while handling finished Game " + finishedMoveRoomId);
                                e.printStackTrace();
                            }
                        }
                );
    }

    public void addUsersScoreToDb(String roomId) {
//        List<GameResult> usersResult = roomList.get(roomId).getUsersGameResult();
//        usersResult.forEach(gameResult -> {
//            System.out.println("user : " + gameResult.getUserId() + " Score : " + gameResult.getScore());
//        });
        MatchHistoryDTO matchResult = roomList.get(roomId).getMatchResult();
        matchHistoryRepository.insertMatch(
                matchResult.getPlayer1Id(),
                matchResult.getPlayer2Id(),
                matchResult.getWinnerId(),
                matchResult.getScorePlayer1(),
                matchResult.getScorePlayer2(),
                matchResult.getRoundsPlayer1(),
                matchResult.getRoundsPlayer2()
        );
    }

    public void insertMove(MoveRequest moveRequest) {
        System.out.println(moveRequest.getMove());
        System.out.println(moveRequest.getRoomId());
        System.out.println(moveRequest.getUserId());

        Room room = roomList.get(moveRequest.getRoomId());
        room.move(moveRequest);
    }

    public GameStatus getRoomState(String userId, String roomId) {
        Room room = roomList.get(roomId);
        Map<String,String> playersUsername = new HashMap<>();
        room.getOnlinePlayersId().forEach(
                id -> {
                    String username = authService.getUsername(id);
                    playersUsername.put(id,username);
                }
        );
        GameStatus roomState = new GameStatus(room.getPlayersScore(),room.getPlayersRoundScore(),room.getPlayersMove(),playersUsername,room.getTotalMove());
        return roomState;
    }

    public GameStartingRequest joinRoom(JoinRoomRequest message, String sessionId) {
        String roomId;
        if(message.getRoomId() != null) {
            roomId = message.getRoomId();
        } else {
            // Generate Room ID
            do { roomId = stringHelper.generateRoomId();}
            while (roomList.containsKey(roomId));
        }
        String username = authService.getUsername(message.getUserId());
        //todo add usernames to redis cache
        OnlineUser user = new OnlineUser(message.getUserId(),sessionId,roomId,username);
        onlineUsers.put(sessionId,user);

        roomList.computeIfAbsent(roomId, id -> {
            Room newRoom = new Room(reactiveClass);
            newRoom.setOnlinePlayers(0);
            newRoom.setId(id);
            newRoom.setupGameMode(message.getGameMode());
            redisService.saveSetData("online_rooms",id);
            return newRoom;
        });

        Room room = roomList.get(roomId);
        if(room.getOnlinePlayers() < 2){
            room.addPlayer(message.getUserId());
            if(room.getOnlinePlayers() == 2){
                if(room.isGameStarted()) {
                    //TODO CONTINUE FROM DISCONNECT FEATURE, RETURN LATEST GAMESTATE
                } else {
                    Map<String,String> playersUsername = new HashMap<>();
                    room.getOnlinePlayersId().forEach(
                            id -> {
                                String uName = authService.getUsername(id);
                                playersUsername.put(id,uName);
                            }
                    );
                    System.out.println("Game for Room " + roomId + " Is Started");
                    return new GameStartingRequest(true,room.getOnlinePlayersId(),roomId,playersUsername);
                }
            }
        }
        List<String> roomCreatorUserId = new ArrayList<>();
        roomCreatorUserId.add(user.getUserId());
        // send back room id to room creator
        return new GameStartingRequest(false,roomCreatorUserId,roomId,null);
    }

    public boolean checkIfRoomExist(String roomID) {
        return redisService.isDataExistInSet("online_rooms",roomID);
    }

    public List<MatchHistoryDTO> getAllMatchHistoryByUserId(String userId) {
        try {
            List<MatchHistory> rawMatchHistory =  matchHistoryRepository.findAllByUserId(userId);
            return rawMatchHistory.stream().map(match -> new MatchHistoryDTO(match)).toList();
        } catch(Exception e) {
            System.out.println("Error when get match history " + e.getMessage());
            return Collections.emptyList();
        }
    }

    public List<MatchHistoryDTO> getLast50MatchHistoryByUserId(String userId) {
        try {
            List<MatchHistory> rawMatchHistory =  matchHistoryRepository.findLast50MatchByUserId(userId);
            return rawMatchHistory.stream().map(match -> new MatchHistoryDTO(match)).toList();
        } catch(Exception e) {
            System.out.println("Error when get match history " + e.getMessage());
            return Collections.emptyList();
        }
    }

}

