package com.familyleague.prediction.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.familyleague.prediction.entity.LeagueRankingPrediction;
import com.familyleague.season.entity.Season;
import com.familyleague.user.entity.AppUser;

public interface LeagueRankingPredictionRepository extends JpaRepository<LeagueRankingPrediction, Long> {

	Optional<LeagueRankingPrediction> findBySeasonAndUser(Season season, AppUser user);

	List<LeagueRankingPrediction> findBySeason(Season season);
}
