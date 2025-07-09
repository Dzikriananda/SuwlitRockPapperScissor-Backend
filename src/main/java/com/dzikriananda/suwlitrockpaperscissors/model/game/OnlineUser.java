package com.dzikriananda.suwlitrockpaperscissors.model.game;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class OnlineUser {
    private String userId;
    private String username;
    private String sessionId;
    private String roomId;

    public OnlineUser(String userId, String sessionId, String roomId,String username){
        this.userId = userId;
        this.sessionId = sessionId;
        this.roomId = roomId;
        this.username = username;
    }
}
