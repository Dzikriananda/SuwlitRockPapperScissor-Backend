package com.dzikriananda.suwlitrockpaperscissors.repository;

import com.dzikriananda.suwlitrockpaperscissors.model.database_model.LeaderboardItem;
import com.dzikriananda.suwlitrockpaperscissors.model.database_model.MatchHistory;
import com.dzikriananda.suwlitrockpaperscissors.model.database_model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

public interface LeaderboardRepository extends JpaRepository<LeaderboardItem,String> {


    @Modifying
    @Transactional
    @Query(value = """
                INSERT INTO leaderboard (user_id, username, score, rank)
                SELECT\s
                    user_id,
                    username,
                    total_score AS score,
                    RANK() OVER (ORDER BY total_score DESC) AS rank
                FROM (
                    SELECT\s
                        u.user_id,\s
                        u.username,
                        SUM(
                            CASE\s
                                WHEN mh.player1_id = u.user_id THEN mh.score_player1
                                WHEN mh.player2_id = u.user_id THEN mh.score_player2
                                ELSE 0\s
                            END
                        ) AS total_score
                    FROM users u
                    LEFT JOIN match_history mh\s
                        ON u.user_id = mh.player1_id\s
                        OR u.user_id = mh.player2_id
                    WHERE u.user_id != 'Bot'
                    GROUP BY u.user_id, u.username
                ) AS scores
                WHERE total_score > 0
                ORDER BY total_score DESC
                ON CONFLICT (user_id) DO UPDATE
                SET username = EXCLUDED.username,
                    score = EXCLUDED.score,
                    rank = EXCLUDED.rank;
            """, nativeQuery = true)
    int updateLeaderBoard();


    @Query(value = "SELECT * FROM LEADERBOARD WHERE user_id = :user_id", nativeQuery = true)
    List<LeaderboardItem> findSingleUserRankPosition(@Param("user_id") String userId);

    @Query(value = """
                SELECT *
                FROM leaderboard
                ORDER BY score DESC
                LIMIT 3;
    """, nativeQuery = true)
    List<LeaderboardItem> findTopThreeLeaderboard();

    @Query(value = """
                SELECT *
                FROM leaderboard
                ORDER BY score DESC
                LIMIT 100;
    """, nativeQuery = true)
    List<LeaderboardItem> findTopHundredLeaderboard();


}
