package com.dzikriananda.suwlitrockpaperscissors.service;

import com.dzikriananda.suwlitrockpaperscissors.interfaces.AuthService;
import com.dzikriananda.suwlitrockpaperscissors.model.database_model.LeaderboardItem;
import com.dzikriananda.suwlitrockpaperscissors.repository.LeaderboardRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Collections;
import java.util.List;

@Service
public class LeaderboardService {

    @Autowired
    LeaderboardRepository leaderboardRepository;

    @Autowired
    AuthService authService;


    @Scheduled(fixedRate = 600000) // 300000 ms = 5 minutes
    @Transactional
    public void updateLeaderboardPeriodically() {
        int updatedRows = leaderboardRepository.updateLeaderBoard();
        System.out.println("Leaderboard updated, rows affected: " + updatedRows);
    }

    public List<LeaderboardItem> getAllLeaderBoard() {
        try {
            List<LeaderboardItem> leaderboardItemList =  leaderboardRepository.findAll();
            return leaderboardItemList;
        } catch(Exception e) {
            System.out.println("Error when get leaderboard " + e.getMessage());
            return Collections.emptyList();
        }
    }

    public List<LeaderboardItem> getTop100LeaderBoard() {
        try {
            List<LeaderboardItem> leaderboardItemList =  leaderboardRepository.findTopHundredLeaderboard();
            return leaderboardItemList;
        } catch(Exception e) {
            System.out.println("Error when get top 100 leaderboard " + e.getMessage());
            return Collections.emptyList();
        }
    }

    public LeaderboardItem getUserGlobalRankPosition(String jwtToken) {
        try {
            String userId = authService.getUserIdByEmailFromJwt(jwtToken);
            System.out.println("User id is "+ userId);
            List<LeaderboardItem> leaderboardItemList = leaderboardRepository.findSingleUserRankPosition(userId);
            if (leaderboardItemList.isEmpty()) {
                System.out.println("No leaderboard entry found for user: " + userId);
                return null;
            } else {
                return leaderboardItemList.get(0);
            }
        } catch(Exception e) {
            System.out.println("Error when get single leaderboard " + e.getMessage());
            return null;
        }
    }
}
