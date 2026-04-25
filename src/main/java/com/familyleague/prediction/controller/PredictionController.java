package com.familyleague.prediction.controller;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.familyleague.common.response.ApiResponse;
import com.familyleague.prediction.dto.LeagueRankingPredictionResponse;
import com.familyleague.prediction.dto.MatchPredictionResponse;
import com.familyleague.prediction.dto.SubmitLeagueRankingPredictionRequest;
import com.familyleague.prediction.dto.SubmitMatchPredictionRequest;
import com.familyleague.prediction.service.PredictionService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/api")
@Tag(name = "7. Prediction", description = "Submit and view match and league ranking predictions")
public class PredictionController {

	private final PredictionService predictionService;

	public PredictionController(PredictionService predictionService) {
		this.predictionService = predictionService;
	}

	@PostMapping("/matches/{matchId}/predictions")
	@Operation(summary = "Submit or update match prediction (before lock time)",
		description = "predictionTypeCode values: MATCH_WINNER, TOSS_WINNER, PLAYER_OF_MATCH. " +
			"predictedTeamId must be teamA or teamB of the match. " +
			"predictedPlayerId must be a player in one of the match teams.")
	public ResponseEntity<ApiResponse<MatchPredictionResponse>> submitMatchPrediction(
			@PathVariable Long matchId,
			@Valid @RequestBody SubmitMatchPredictionRequest request,
			@AuthenticationPrincipal UserDetails userDetails) {
		return ResponseEntity.ok(ApiResponse.ok("Prediction submitted.",
				predictionService.submitMatchPrediction(matchId, request, userDetails.getUsername())));
	}

	@GetMapping("/matches/{matchId}/predictions/me")
	@Operation(summary = "View your own prediction for a match")
	public ResponseEntity<ApiResponse<MatchPredictionResponse>> getMyMatchPrediction(
			@PathVariable Long matchId,
			@AuthenticationPrincipal UserDetails userDetails) {
		return ResponseEntity.ok(ApiResponse.ok(
				predictionService.getMyMatchPrediction(matchId, userDetails.getUsername())));
	}

	@GetMapping("/matches/{matchId}/predictions")
	@Operation(summary = "View ALL users' predictions for a match (only visible after prediction lock time)")
	public ResponseEntity<ApiResponse<List<MatchPredictionResponse>>> getAllMatchPredictions(
			@PathVariable Long matchId,
			@AuthenticationPrincipal UserDetails userDetails) {
		return ResponseEntity.ok(ApiResponse.ok(
				predictionService.getAllMatchPredictions(matchId, userDetails.getUsername())));
	}

	@PostMapping("/seasons/{seasonId}/ranking-predictions")
	@Operation(summary = "Submit or update league ranking prediction (before season ranking lock)",
		description = "Include ALL teams in the season. Each team gets a unique rank 1 to N.")
	public ResponseEntity<ApiResponse<LeagueRankingPredictionResponse>> submitRankingPrediction(
			@PathVariable Long seasonId,
			@Valid @RequestBody SubmitLeagueRankingPredictionRequest request,
			@AuthenticationPrincipal UserDetails userDetails) {
		return ResponseEntity.ok(ApiResponse.ok("Ranking prediction submitted.",
				predictionService.submitLeagueRankingPrediction(seasonId, request, userDetails.getUsername())));
	}

	@GetMapping("/seasons/{seasonId}/ranking-predictions/me")
	@Operation(summary = "View your own league ranking prediction for a season")
	public ResponseEntity<ApiResponse<LeagueRankingPredictionResponse>> getMyRankingPrediction(
			@PathVariable Long seasonId,
			@AuthenticationPrincipal UserDetails userDetails) {
		return ResponseEntity.ok(ApiResponse.ok(
				predictionService.getMyLeagueRankingPrediction(seasonId, userDetails.getUsername())));
	}
}
