package com.dzikriananda.multimatic_backend.model.game;


import lombok.Getter;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
public class GameStartingRequest {
    private boolean gameStart;
    private List<String> userId;

    public GameStartingRequest(boolean gameStart,List<String> userId){
        this.gameStart = gameStart;
        this.userId = userId;
    }
}
