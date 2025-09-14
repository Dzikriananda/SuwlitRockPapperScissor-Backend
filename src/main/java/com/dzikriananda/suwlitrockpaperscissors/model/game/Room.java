package com.dzikriananda.suwlitrockpaperscissors.model.game;
import com.dzikriananda.suwlitrockpaperscissors.dto.MatchHistoryDTO;
import com.dzikriananda.suwlitrockpaperscissors.enums.GameMode;
import com.dzikriananda.suwlitrockpaperscissors.enums.OnlineStatus;
import com.dzikriananda.suwlitrockpaperscissors.enums.Result;
import com.dzikriananda.suwlitrockpaperscissors.service.BroadcastEventService;
import lombok.Getter;
import lombok.Setter;

import java.util.*;
import java.util.concurrent.ThreadLocalRandom;

@Getter
@Setter
public class Room {
    private String id;
    private int onlinePlayers;
    private List<String> onlinePlayersId;
    private Map<String, Integer> playersScore;
    private Map<String, Move> playersMove;
    private RockScissorsPaper rockScissorsPaper;
    private Map<String, Boolean> isPlayersMoveReady;
    private Map<String, OnlineStatus> playersOnlineStatus;
    private boolean isGameStarted;
    private GameMode gameMode;
    private int currentRound;
    private int currentMove;
    private int totalMove;
    private Map<String, Integer> playersRoundScore;
    private final int maxRound;
    private final int maxPlay;
    private final BroadcastEventService broadcastEventService;
    private List<GameResult> usersGameResult;
    private final int scoreMultiplier;
    private MatchHistoryDTO matchResult;



    public Room(BroadcastEventService broadcastEventService) {
        this.onlinePlayersId = new ArrayList<>();
        this.playersScore = new HashMap<>();
        this.playersMove = new HashMap<>();
        this.isPlayersMoveReady = new HashMap<>();
        this.playersOnlineStatus = new HashMap<>();
        this.rockScissorsPaper = new RockScissorsPaper();
        this.isGameStarted = false;
        this.currentRound = 0;
        this.currentMove = 0;
        this.playersRoundScore = new HashMap<>();
        this.maxRound = 3;
        this.maxPlay = 5;
        this.broadcastEventService = broadcastEventService;
        this.usersGameResult = new ArrayList<>();
        this.scoreMultiplier = 50;
        this.totalMove = 0;
        this.matchResult = new MatchHistoryDTO();
    }


    public void move(MoveRequest playerMove) {
        System.out.println(playerMove.getUserId());
        System.out.println(playerMove.getMove());
        System.out.println("===============================");
        playersMove.put(playerMove.getUserId(),playerMove.getMove());
        isPlayersMoveReady.put(playerMove.getUserId(),true);
        playersOnlineStatus.forEach((id,userStatus) -> {
            if(userStatus.equals(OnlineStatus.OFFLINE)){
                moveAutoPilot(id);
            }
            if(Objects.equals(id, "Bot")) {
                moveAutoPilot(id);
            }
        });
        System.out.println("is players ready" + isPlayersMoveReady.toString());
        if( isPlayersMoveReady.get(onlinePlayersId.get(0)) && isPlayersMoveReady.get(onlinePlayersId.get(1)) ){
            System.out.println("play game");
            play();
        }
    }

    public void moveAutoPilot(String userId) {
        int random = ThreadLocalRandom.current().nextInt(1, 4);
        System.out.println("Move Auto Pilot with rand value : "+random);
        Move randomMove = switch (random) {
            case 1 -> Move.ROCK;
            case 2 -> Move.PAPER;
            case 3 -> Move.SCISSORS;
            default -> Move.SCISSORS;
        };
        playersMove.put(userId, randomMove);
        isPlayersMoveReady.put(userId,true);
    }



    public void play() {
        isGameStarted = true;
        String playerOneId = onlinePlayersId.get(0);
        String playerTwoId = onlinePlayersId.get(1);
        Move playerOneMove = playersMove.get(playerOneId);
        Move playerTwoMove = playersMove.get(playerTwoId);
        Result roundResult = rockScissorsPaper.play(playerOneMove,playerTwoMove);
        System.out.println(roundResult);
        if(roundResult.equals(Result.PLAYER1_WINS)) {
            int currentPlayerOneScore = playersScore.get(playerOneId);
            currentPlayerOneScore = currentPlayerOneScore + 1;
            playersScore.put(playerOneId,currentPlayerOneScore);
        } else if (roundResult.equals(Result.PLAYER2_WINS)) {
            int currentPlayerTwoScore = playersScore.get(playerTwoId);
            currentPlayerTwoScore = currentPlayerTwoScore + 1;
            playersScore.put(playerTwoId,currentPlayerTwoScore);
        } else {
            //Draw
        }
        System.out.println(playersScore);
        totalMove++;
        //Dont need to clear playersMove as the autopilot is based on userOnline status, not nullability of playersMove
//        playersMove.clear();
        currentMove++;
        isPlayersMoveReady.put(playerOneId,false);
        isPlayersMoveReady.put(playerTwoId,false);
        if(currentMove == maxPlay){
            finishRound();
            if(currentRound == maxRound) {
                finishGame();
            }
        } else {
            broadcastEventService.broadcastGameResultRoomId(id);
        }
    }

    public void finishGame() {
        MatchHistoryDTO matchResult = new MatchHistoryDTO();
        String playerOneId = onlinePlayersId.get(0);
        String playerTwoId = onlinePlayersId.get(1);
        int playerOneRoundsScore = playersRoundScore.get(playerOneId);
        int playerTwoRoundsScore = playersRoundScore.get(playerTwoId);
        int playerOneGameScore = playerOneRoundsScore * scoreMultiplier;
        int playerTwoGameScore = playerTwoRoundsScore * scoreMultiplier;
        matchResult.setPlayer1Id(playerOneId);
        matchResult.setPlayer2Id(playerTwoId);
        matchResult.setScorePlayer1(playerOneGameScore);
        matchResult.setScorePlayer2(playerTwoGameScore);
        matchResult.setRoundsPlayer1(playerOneRoundsScore);
        matchResult.setRoundsPlayer2(playerTwoRoundsScore);
        String winnerId;
        if(playersRoundScore.get(playerOneId) > playersRoundScore.get(playerTwoId)) {
            winnerId = playerOneId;
        } else if (playersRoundScore.get(playerOneId) < playersRoundScore.get(playerTwoId)) {
            winnerId = playerTwoId;
        } else {
            winnerId = null;
        }
        matchResult.setWinnerId(winnerId);
        this.matchResult = matchResult;

        playersRoundScore.forEach((id,score) -> {
            GameResult userResult = new GameResult(id,score * scoreMultiplier);
            usersGameResult.add(userResult);
        });


        broadcastEventService.broadcastFinishedRoom(id);
    }

    public void finishRound(){
        currentMove = 0;
        String playerOneId = onlinePlayersId.get(0);
        String playerTwoId = onlinePlayersId.get(1);
        int playerOneScore = playersScore.get(playerOneId);
        int playerTwoScore = playersScore.get(playerTwoId);
        if(playerOneScore > playerTwoScore){
            int playerOneRoundScore = playersRoundScore.get(playerOneId);
            playerOneRoundScore++;
            playersRoundScore.put(playerOneId,playerOneRoundScore);
        } else if(playerOneScore < playerTwoScore) {
            int playerTwoRoundScore = playersRoundScore.get(playerTwoId);
            playerTwoRoundScore++;
            playersRoundScore.put(playerTwoId,playerTwoRoundScore);
        }
        System.out.println("Round Finished, score : "+ playersRoundScore);
        playersScore.replaceAll((playerId, score) -> 0);
        currentRound++;
        broadcastEventService.broadcastGameResultRoomId(id);

    }

    public void disconnectPlayer(String userId){
        if(playersOnlineStatus.get(userId).equals(OnlineStatus.ONLINE)) {
            onlinePlayers--;
            playersOnlineStatus.put(userId,OnlineStatus.OFFLINE);
            System.out.println("USER with USERID " + userId + "At Room " + id + " Has Been Disconnected");
        } else {
            System.out.println("Disconnected User Try to disconenct Violation " + userId + "At Room " + id);
        }
    }

    public boolean isUserOnline(String userId) {
        return playersOnlineStatus.get(userId).equals(OnlineStatus.ONLINE);
    }

    public Move getPlayerMove(String userId) {
        Move move = playersMove.get(userId);
        return move;
    }



    public void addPlayer(String id) {
        onlinePlayersId.add(id);
        playersOnlineStatus.put(id,OnlineStatus.ONLINE);
        onlinePlayers++;
        if(!isGameStarted){
            isPlayersMoveReady.put(id,false);
            playersScore.put(id,0);
            playersRoundScore.put(id,0);
        }
//        isPlayersReady.put(id,true);
    }

    public void setupGameMode(GameMode gameMode) {
        this.gameMode = gameMode;
        if(gameMode == GameMode.VSBOT)  {
            addPlayer("Bot");
        }
    }
}
