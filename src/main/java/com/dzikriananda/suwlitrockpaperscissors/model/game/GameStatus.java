package com.dzikriananda.suwlitrockpaperscissors.model.game;

import lombok.Getter;
import lombok.Setter;

import java.util.Map;

@Getter
@Setter
public class GameStatus {
    private Map<String, Integer> playersScore;
    private Map<String, Integer> playersRoundScore;
    private Map<String, String> playersUsername;
    private Map<String, Move> playerLastMove;
    private int totalMoves;

    public GameStatus(Map<String, Integer> playersScore,Map<String, Integer> playersRoundScore,Map<String, Move> playerLastMove,Map<String, String> playersUsername,int totalMoves){
        this.playersScore = playersScore;
        this.playersRoundScore = playersRoundScore;
        this.playerLastMove = playerLastMove;
        this.playersUsername = playersUsername;
        this.totalMoves = totalMoves;
    }
}
