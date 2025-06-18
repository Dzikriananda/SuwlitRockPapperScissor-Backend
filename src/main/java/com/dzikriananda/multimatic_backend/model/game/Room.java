package com.dzikriananda.multimatic_backend.model.game;
import com.dzikriananda.multimatic_backend.enums.OnlineStatus;
import com.dzikriananda.multimatic_backend.enums.Result;
import lombok.Getter;
import lombok.Setter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Getter
@Setter
public class Room {
    private String id;
    private int onlinePlayers;
    private List<String> onlinePlayersId;
    private Map<String, Integer> playersScore;
    private Map<String, Move> playersMove;
    private RockScissorsPaper rockScissorsPaper;
    private Map<String, Boolean> isPlayersReady;
    private Map<String, OnlineStatus> playersOnlineStatus;
    private boolean isGameStarted;
    private int currentRound;
    private int currentMove;
    private Map<String, Integer> playersRoundScore;



    public Room() {
        this.onlinePlayersId = new ArrayList<>();
        this.playersScore = new HashMap<>();
        this.playersMove = new HashMap<>();
        this.isPlayersReady = new HashMap<>();
        this.playersOnlineStatus = new HashMap<>();
        this.rockScissorsPaper = new RockScissorsPaper();
        this.isGameStarted = false;
        this.currentRound = 0;
        this.currentMove = 0;
        this.playersRoundScore = new HashMap<>();

    }


    public void move(MoveRequest playerMove) {
        System.out.println(playerMove.getUserId());
        System.out.println(playerMove.getMove());
        System.out.println("===============================");
        playersMove.put(playerMove.getUserId(),playerMove.getMove());
        isPlayersReady.put(playerMove.getUserId(),true);
        if(playersMove.get(onlinePlayersId.get(0)) != null && playersMove.get(onlinePlayersId.get(1)) != null){
            play();
        }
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
        playersMove.clear();
        currentMove++;
        isPlayersReady.put(playerOneId,false);
        isPlayersReady.put(playerTwoId,false);
        if(currentMove == 2){
            finishRound();
            if(currentRound == 3) {
                finishGame();
            }
        }
    }

    public void finishGame() {
        System.out.println("Game Finished");
        System.out.println(playersRoundScore);
    }

    public void finishRound(){
        System.out.println("Round Finished");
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
        playersScore.replaceAll((playerId, score) -> 0);
        currentRound++;

    }

    public void disconnectPlayer(String userId){
        onlinePlayers--;
        playersOnlineStatus.put(userId,OnlineStatus.OFFLINE);
        System.out.println("USER with USERID " + userId + "At Room " + id + " Has Been Disconnected");
    }



    public void addPlayer(String id) {
        onlinePlayersId.add(id);
        playersOnlineStatus.put(id,OnlineStatus.ONLINE);
        onlinePlayers++;
        if(!isGameStarted){
            playersScore.put(id,0);
            playersRoundScore.put(id,0);
        }
//        isPlayersReady.put(id,true);
    }
}
