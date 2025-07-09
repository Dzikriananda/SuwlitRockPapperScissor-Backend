package com.dzikriananda.suwlitrockpaperscissors.model.game;


import lombok.Getter;
import lombok.Setter;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Getter
@Setter
public class GameStartingRequest {
    private boolean gameStart;
    private List<String> userId;
    private String roomId;
    private Map<String,String> playersUsername;

    public GameStartingRequest(boolean gameStart,List<String> userId,String roomId,Map<String,String> playersUsername){
        this.gameStart = gameStart;
        this.userId = userId;
        this.roomId = roomId;
        if(playersUsername != null) {
            this.playersUsername = playersUsername;
        } else {
            playersUsername = new HashMap<>();
        }
    }
}
