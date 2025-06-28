package com.dzikriananda.suwlitrockpaperscissors.model.game;



import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class JoinRoomRequest {
    private String userId;
    private String roomId;

    public JoinRoomRequest() {
    }

    public JoinRoomRequest(String userId,String roomId) {
        this.userId=userId;
        this.roomId = roomId;
    }

}