package com.familyleague.leaderboard.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.familyleague.leaderboard.entity.Leaderboard;
import com.familyleague.season.entity.Season;

public interface LeaderboardRepository extends JpaRepository<Leaderboard, Long> {

	Optional<Leaderboard> findTopBySeasonOrderByCalculatedAtDesc(Season season);
}
