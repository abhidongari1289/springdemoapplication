package com.familyleague.prediction.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.familyleague.match.entity.LeagueMatch;
import com.familyleague.prediction.entity.MatchPrediction;
import com.familyleague.user.entity.AppUser;

public interface MatchPredictionRepository extends JpaRepository<MatchPrediction, Long> {

	Optional<MatchPrediction> findByMatchAndUser(LeagueMatch match, AppUser user);

	List<MatchPrediction> findByMatch(LeagueMatch match);
}
