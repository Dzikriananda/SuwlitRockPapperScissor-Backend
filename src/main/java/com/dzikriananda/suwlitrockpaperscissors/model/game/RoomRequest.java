package com.dzikriananda.suwlitrockpaperscissors.model.game;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class RoomRequest {
    private String userId;
    private String roomId;
    private String move;

    public RoomRequest() {
    }

    public RoomRequest(String userId,String roomId,String move) {
        this.userId=userId;
        this.roomId = roomId;
        this.move = move;
    }

}