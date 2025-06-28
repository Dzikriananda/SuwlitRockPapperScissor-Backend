package com.dzikriananda.suwlitrockpaperscissors.model.game;

import lombok.Getter;
import lombok.Setter;

import java.util.Map;

@Getter
@Setter
public class GameStatus {
    private Map<String, Integer> playersScore;
    private Map<String, Integer> playersRoundScore;
    private Move playerLastMove;

    public GameStatus(Map<String, Integer> playersScore,Map<String, Integer> playersRoundScore,Move playerLastMove){
        this.playersScore = playersScore;
        this.playersRoundScore = playersRoundScore;
        this.playerLastMove = playerLastMove;
    }
}
