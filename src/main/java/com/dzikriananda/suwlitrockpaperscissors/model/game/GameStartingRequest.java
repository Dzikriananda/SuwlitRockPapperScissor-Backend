package com.dzikriananda.suwlitrockpaperscissors.model.game;


import lombok.Getter;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
public class GameStartingRequest {
    private boolean gameStart;
    private List<String> userId;
    private String roomId;

    public GameStartingRequest(boolean gameStart,List<String> userId,String roomId){
        this.gameStart = gameStart;
        this.userId = userId;
        this.roomId = roomId;
    }
}
