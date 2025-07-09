package com.dzikriananda.suwlitrockpaperscissors.model.game;


import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class RoomCheckResponse {
    private boolean exist;
    public RoomCheckResponse(boolean exist) {
        this.exist = exist;
    }
}
