package com.dzikriananda.suwlitrockpaperscissors.model.game;


import lombok.Getter;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
public class GameStatusWrapperForBroadcast {
    private GameStatus gameStatus;
    private List<String> userIds;

    public GameStatusWrapperForBroadcast(GameStatus gameStatus,List<String> userIds) {
        this.gameStatus = gameStatus;
        this.userIds = userIds;
    }
}
