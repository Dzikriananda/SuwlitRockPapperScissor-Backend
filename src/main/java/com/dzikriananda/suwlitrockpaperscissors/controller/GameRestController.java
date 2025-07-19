package com.dzikriananda.suwlitrockpaperscissors.controller;

import com.dzikriananda.suwlitrockpaperscissors.dto.MatchHistoryDTO;
import com.dzikriananda.suwlitrockpaperscissors.model.game.GameStatus;
import com.dzikriananda.suwlitrockpaperscissors.model.game.RoomCheckResponse;
import com.dzikriananda.suwlitrockpaperscissors.service.GameService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/game")
public class GameRestController {
    @Autowired
    GameService gameService;

    @GetMapping("/game-status")
    public ResponseEntity<GameStatus> getGameState(@RequestParam String roomId, @RequestParam String userId) {
        GameStatus gameStatus = gameService.getRoomState(userId,roomId);
        return ResponseEntity.ok().body(gameStatus);
    }

    @GetMapping("/is-room-exist")
    public ResponseEntity<RoomCheckResponse> checkIfRoomExist(@RequestParam String roomId) {
        boolean isRoomExist = gameService.checkIfRoomExist(roomId);
        RoomCheckResponse response = new RoomCheckResponse(isRoomExist);
        return ResponseEntity.ok().body(response);
    }

    @GetMapping("/match-history")
    public ResponseEntity<List<MatchHistoryDTO>>  getUserMatchHistory(@RequestParam String userId) {
        List<MatchHistoryDTO> userMatchHistory = gameService.getAllMatchHistoryByUserId(userId);
        return ResponseEntity.ok().body(userMatchHistory);
    }

}
