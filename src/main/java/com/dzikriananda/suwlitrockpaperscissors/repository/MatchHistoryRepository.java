package com.dzikriananda.suwlitrockpaperscissors.repository;
import com.dzikriananda.suwlitrockpaperscissors.model.database_model.MatchHistory;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

public interface MatchHistoryRepository extends JpaRepository<MatchHistory, UUID> {

    @Query(value = """
        SELECT * FROM match_history 
        WHERE player1_id = :userId OR player2_id = :userId
        ORDER BY match_time DESC
        """, nativeQuery = true)
    List<MatchHistory> findAllByUserId(@Param("userId") String userId);

    @Query(value = """
        SELECT * FROM match_history 
        WHERE player1_id = :userId OR player2_id = :userId
        ORDER BY match_time DESC LIMIT 50
        """, nativeQuery = true)
    List<MatchHistory> findLast50MatchByUserId(@Param("userId") String userId);

    @Query(value = """
        SELECT * FROM match_history 
        WHERE winner_id = :userId
        ORDER BY match_time DESC
        """, nativeQuery = true)
    List<MatchHistory> findWinsByUserId(@Param("userId") String userId);

    @Query(value = """
        SELECT * FROM match_history 
        ORDER BY match_time DESC 
        LIMIT 10
        """, nativeQuery = true)
    List<MatchHistory> findTop10RecentMatches();

    @Query(value = """
        SELECT 
            u.user_id, u.username, 
            SUM(CASE WHEN mh.player1_id = u.user_id THEN mh.score_player1
                     WHEN mh.player2_id = u.user_id THEN mh.score_player2
                     ELSE 0 END) AS total_score
        FROM users u
        LEFT JOIN match_history mh 
            ON u.user_id = mh.player1_id OR u.user_id = mh.player2_id
        GROUP BY u.user_id, u.username
        ORDER BY total_score DESC
        LIMIT 10
        """, nativeQuery = true)
    List<Object[]> findTopGlobalScores();

    @Query(value = """
        SELECT 
            SUM(CASE WHEN player1_id = :userId THEN rounds_player1 
                     WHEN player2_id = :userId THEN rounds_player2
                     ELSE 0 END) 
        FROM match_history
        """, nativeQuery = true)
    Integer findTotalRoundsWonByUser(@Param("userId") String userId);

    @Transactional
    @Modifying
    @Query(value = """
    INSERT INTO match_history (
        player1_id, player2_id, winner_id,
        score_player1, score_player2, rounds_player1, rounds_player2
    ) VALUES (
        :player1Id, :player2Id, :winnerId,
        :scorePlayer1, :scorePlayer2, :roundsPlayer1, :roundsPlayer2
    )
""", nativeQuery = true)
    void insertMatch(
            @Param("player1Id") String player1Id,
            @Param("player2Id") String player2Id,
            @Param("winnerId") String winnerId,
            @Param("scorePlayer1") int scorePlayer1,
            @Param("scorePlayer2") int scorePlayer2,
            @Param("roundsPlayer1") int roundsPlayer1,
            @Param("roundsPlayer2") int roundsPlayer2
    );
}