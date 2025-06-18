package com.dzikriananda.multimatic_backend.model.game;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class OnlineUser {
    private String userId;
    private String sessionId;
    private String roomId;

    public OnlineUser(String userId, String sessionId, String roomId){
        this.userId = userId;
        this.sessionId = sessionId;
        this.roomId = roomId;
    }
}
