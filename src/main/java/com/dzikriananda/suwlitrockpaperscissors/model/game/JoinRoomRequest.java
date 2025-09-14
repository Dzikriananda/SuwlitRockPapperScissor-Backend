package com.dzikriananda.suwlitrockpaperscissors.model.game;



import com.dzikriananda.suwlitrockpaperscissors.enums.GameMode;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class JoinRoomRequest {
    private String userId;
    private String roomId;
    private GameMode gameMode;

    public JoinRoomRequest() {
    }

    public JoinRoomRequest(String userId,String roomId,GameMode gameMode) {
        this.userId=userId;
        this.roomId = roomId;
        this.gameMode = gameMode;
    }

}