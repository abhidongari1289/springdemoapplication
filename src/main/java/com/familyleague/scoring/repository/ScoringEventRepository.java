package com.familyleague.scoring.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import com.familyleague.scoring.entity.ScoringEvent;
import com.familyleague.season.entity.Season;

public interface ScoringEventRepository extends JpaRepository<ScoringEvent, Long> {

	List<ScoringEvent> findBySeasonAndMatchId(Season season, Long matchId);

	@Query("SELECT se.user.id, SUM(se.pointsAwarded) FROM ScoringEvent se WHERE se.season = :season GROUP BY se.user.id")
	List<Object[]> sumPointsByUserForSeason(Season season);

	void deleteBySeasonAndMatchId(Season season, Long matchId);
}
