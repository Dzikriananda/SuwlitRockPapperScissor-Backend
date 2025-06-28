package com.dzikriananda.suwlitrockpaperscissors.model.game;


import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class GameResult {
    private String userId;
    private int score;

    public GameResult(String userId, int score) {
        this.userId  = userId;
        this.score = score;
    }
}
