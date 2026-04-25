package com.familyleague.scoring.service;

import com.familyleague.result.entity.MatchResult;
import com.familyleague.season.entity.Season;

public interface ScoringService {

	void calculateMatchScores(MatchResult matchResult);

	void calculateSeasonRankingScores(Season season);
}
