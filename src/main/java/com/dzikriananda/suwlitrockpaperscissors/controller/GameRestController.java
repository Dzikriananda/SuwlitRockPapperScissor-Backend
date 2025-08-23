package com.dzikriananda.suwlitrockpaperscissors.controller;

import com.dzikriananda.suwlitrockpaperscissors.dto.MatchHistoryDTO;
import com.dzikriananda.suwlitrockpaperscissors.model.ResponseClass;
import com.dzikriananda.suwlitrockpaperscissors.model.database_model.LeaderboardItem;
import com.dzikriananda.suwlitrockpaperscissors.model.game.GameStatus;
import com.dzikriananda.suwlitrockpaperscissors.model.game.RoomCheckResponse;
import com.dzikriananda.suwlitrockpaperscissors.service.GameService;
import com.dzikriananda.suwlitrockpaperscissors.service.LeaderboardService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/game")
public class GameRestController {
    @Autowired
    GameService gameService;

    @Autowired
    LeaderboardService leaderboardService;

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
        //Should fetchuser id from jwt because a valid user can access another user history
        List<MatchHistoryDTO> userMatchHistory = gameService.getLast50MatchHistoryByUserId(userId);
        return ResponseEntity.ok().body(userMatchHistory);
    }

    @GetMapping("/top-global-100")
    public ResponseEntity<ResponseClass<List<LeaderboardItem>>> getTopGlobal100() {
        List<LeaderboardItem> leaderboardItemList = leaderboardService.getTop100LeaderBoard();
        ResponseClass<List<LeaderboardItem>> response = new ResponseClass<>(leaderboardItemList,"Success","Fetched Top 100 Players");
        return ResponseEntity.ok().body(response);
    }
    @GetMapping("/user-global-rank-position")
    public ResponseEntity<ResponseClass> getUserRankPosition(@RequestHeader("Authorization") String authHeader) {
        String token = authHeader.replace("Bearer ", "");
        LeaderboardItem leaderboardItem = leaderboardService.getUserGlobalRankPosition(token);
        if(leaderboardItem != null) {
            ResponseClass<LeaderboardItem> data = new ResponseClass<>(leaderboardItem,"Success","Fetched Global Rank");
            return ResponseEntity.ok().body(data);
        } else {
            ResponseClass emptyData = new ResponseClass<>(null,"Empty","Fetched Global Rank");
            return ResponseEntity.ok().body(emptyData);
        }
    }
}
