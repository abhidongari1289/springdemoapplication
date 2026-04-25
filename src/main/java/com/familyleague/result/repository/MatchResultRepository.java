package com.familyleague.result.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.familyleague.match.entity.LeagueMatch;
import com.familyleague.result.entity.MatchResult;

public interface MatchResultRepository extends JpaRepository<MatchResult, Long> {

	Optional<MatchResult> findByMatch(LeagueMatch match);
}
