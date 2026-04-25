package com.familyleague.prediction.service;

import java.util.List;

import com.familyleague.prediction.dto.LeagueRankingPredictionResponse;
import com.familyleague.prediction.dto.MatchPredictionResponse;
import com.familyleague.prediction.dto.SubmitLeagueRankingPredictionRequest;
import com.familyleague.prediction.dto.SubmitMatchPredictionRequest;

public interface PredictionService {

	MatchPredictionResponse submitMatchPrediction(Long matchId, SubmitMatchPredictionRequest request, String email);

	MatchPredictionResponse getMyMatchPrediction(Long matchId, String email);

	List<MatchPredictionResponse> getAllMatchPredictions(Long matchId, String email);

	LeagueRankingPredictionResponse submitLeagueRankingPrediction(Long seasonId,
			SubmitLeagueRankingPredictionRequest request, String email);

	LeagueRankingPredictionResponse getMyLeagueRankingPrediction(Long seasonId, String email);
}
