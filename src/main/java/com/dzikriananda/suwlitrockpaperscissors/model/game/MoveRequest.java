package com.dzikriananda.suwlitrockpaperscissors.model.game;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class MoveRequest {
    private String userId;
    private String roomId;
    private Move move;

    public MoveRequest() {
    }

    @JsonCreator
    public MoveRequest(
            @JsonProperty("userId") String userId,
            @JsonProperty("roomId") String roomId,
            @JsonProperty("move") String move
    ) {
        this.userId = userId;
        this.roomId = roomId;
        this.move = Move.valueOf(move.toUpperCase());
    }
}