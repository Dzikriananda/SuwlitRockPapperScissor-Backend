package com.dzikriananda.suwlitrockpaperscissors.model.database_model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.ZonedDateTime;
import java.util.UUID;

@Entity
@Getter
@Setter
@Table(name = "match_history")
public class MatchHistory {

    @Id
    @GeneratedValue(generator = "UUID")
    @Column(name = "id", updatable = false, nullable = false)
    private UUID id;

    @ManyToOne
    @JoinColumn(name = "player1_id", referencedColumnName = "user_id", nullable = false)
    private User player1;

    @ManyToOne
    @JoinColumn(name = "player2_id", referencedColumnName = "user_id", nullable = false)
    private User player2;

    @ManyToOne
    @JoinColumn(name = "winner_id", referencedColumnName = "user_id")
    private User winner;

    @Column(name = "match_time", nullable = false)
    private ZonedDateTime matchTime = ZonedDateTime.now();

    @Column(name = "score_player1", nullable = false)
    private int scorePlayer1 = 0;

    @Column(name = "score_player2", nullable = false)
    private int scorePlayer2 = 0;

    @Column(name = "rounds_player1", nullable = false)
    private int roundsPlayer1 = 0;

    @Column(name = "rounds_player2", nullable = false)
    private int roundsPlayer2 = 0;
}

