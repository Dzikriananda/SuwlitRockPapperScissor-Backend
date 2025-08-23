package com.dzikriananda.suwlitrockpaperscissors.model.database_model;


import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

import java.util.UUID;

@Entity
@Getter
@Setter
@Table(name = "leaderboard")
public class LeaderboardItem {

    @Id
    @Column(name = "user_id", updatable = true, nullable = false)
    private String id;


    @Column(name = "username", nullable = false)
    private String username;

    @Column(nullable = false)
    private int score;

    @Column(name = "rank", nullable = false)
    private int rank;
}
