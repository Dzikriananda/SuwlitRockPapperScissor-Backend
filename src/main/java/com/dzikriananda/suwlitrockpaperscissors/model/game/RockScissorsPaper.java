package com.dzikriananda.suwlitrockpaperscissors.model.game;

import com.dzikriananda.suwlitrockpaperscissors.enums.Result;
import org.springframework.stereotype.Component;

@Component
public class RockScissorsPaper {

    public RockScissorsPaper(){
        System.out.println("Rock Paper Scissors Instantiated");
    }

    public Result play(Move player1, Move player2) {
        if (player1 == player2) {
            return Result.DRAW;
        }

        switch (player1) {
            case ROCK:
                return (player2 == Move.SCISSORS) ? Result.PLAYER1_WINS : Result.PLAYER2_WINS;
            case PAPER:
                return (player2 == Move.ROCK) ? Result.PLAYER1_WINS : Result.PLAYER2_WINS;
            case SCISSORS:
                return (player2 == Move.PAPER) ? Result.PLAYER1_WINS : Result.PLAYER2_WINS;
            default:
                throw new IllegalArgumentException("Invalid move");
        }
    }

}
