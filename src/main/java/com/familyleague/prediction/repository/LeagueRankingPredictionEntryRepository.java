package com.familyleague.prediction.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.familyleague.prediction.entity.LeagueRankingPrediction;
import com.familyleague.prediction.entity.LeagueRankingPredictionEntry;

public interface LeagueRankingPredictionEntryRepository extends JpaRepository<LeagueRankingPredictionEntry, Long> {

	List<LeagueRankingPredictionEntry> findByLeagueRankingPredictionOrderByPredictedRankAsc(
			LeagueRankingPrediction prediction);

	void deleteByLeagueRankingPrediction(LeagueRankingPrediction prediction);
}
