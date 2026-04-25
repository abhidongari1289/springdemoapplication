package com.familyleague.match.repository;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import com.familyleague.match.entity.LeagueMatch;
import com.familyleague.season.entity.Season;

public interface LeagueMatchRepository extends JpaRepository<LeagueMatch, Long> {

	boolean existsBySeasonAndMatchNumber(Season season, Integer matchNumber);

	List<LeagueMatch> findBySeasonOrderByMatchNumberAsc(Season season);

	Page<LeagueMatch> findBySeasonOrderByMatchNumberAsc(Season season, Pageable pageable);

	/** Matches whose prediction window closes between now and the given cutoff (upcoming lock) */
	@Query("SELECT m FROM LeagueMatch m WHERE m.predictionLockAt > :now AND m.predictionLockAt <= :cutoff")
	List<LeagueMatch> findMatchesLockingBetween(Instant now, Instant cutoff);

	Optional<LeagueMatch> findFirstBySeasonOrderByStartTimeAsc(Season season);
}
