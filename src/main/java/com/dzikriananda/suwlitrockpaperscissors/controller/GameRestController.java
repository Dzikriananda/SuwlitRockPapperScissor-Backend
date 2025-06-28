package com.dzikriananda.suwlitrockpaperscissors.controller;

import com.dzikriananda.suwlitrockpaperscissors.model.game.GameStatus;
import com.dzikriananda.suwlitrockpaperscissors.service.GameService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/game")
public class GameRestController {
    @Autowired
    GameService gameService;


    @GetMapping("/game-status")
    public GameStatus getGameState(@RequestParam String roomId, @RequestParam String userId) {
        return gameService.getRoomState(userId,roomId);
    }

}
