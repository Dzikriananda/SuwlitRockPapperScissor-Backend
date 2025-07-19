package com.dzikriananda.suwlitrockpaperscissors.dto;


import com.dzikriananda.suwlitrockpaperscissors.model.database_model.MatchHistory;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class MatchHistoryDTO {
    private String player1Id;
    private String player2Id;
    private String winnerId;
    private int scorePlayer1;
    private int scorePlayer2;
    private int roundsPlayer1;
    private int roundsPlayer2;

    public MatchHistoryDTO(MatchHistory match) {
        this.player1Id = match.getPlayer1().getUserId();
        this.player2Id = match.getPlayer2().getUserId();
        this.winnerId = match.getWinner() != null ? match.getWinner().getUserId() : null;
        this.scorePlayer1 = match.getScorePlayer1();
        this.scorePlayer2 = match.getScorePlayer2();
        this.roundsPlayer1 = match.getRoundsPlayer1();
        this.roundsPlayer2 = match.getRoundsPlayer2();
    }
}
