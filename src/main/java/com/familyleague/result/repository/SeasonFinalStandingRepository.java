package com.familyleague.result.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.familyleague.result.entity.SeasonFinalStanding;
import com.familyleague.season.entity.Season;

public interface SeasonFinalStandingRepository extends JpaRepository<SeasonFinalStanding, Long> {

	List<SeasonFinalStanding> findBySeasonOrderByFinalRankAsc(Season season);

	Optional<SeasonFinalStanding> findBySeasonAndTeamId(Season season, Long teamId);

	void deleteBySeasonId(Long seasonId);
}
