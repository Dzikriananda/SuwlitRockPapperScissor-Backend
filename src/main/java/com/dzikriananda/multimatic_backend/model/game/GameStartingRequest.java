package com.dzikriananda.multimatic_backend.model.game;


import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class GameStartingRequest {
    private boolean gameStart;

    public GameStartingRequest(boolean gameStart){
        this.gameStart = gameStart;
    }
}
