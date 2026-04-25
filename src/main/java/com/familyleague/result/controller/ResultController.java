package com.familyleague.result.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.familyleague.common.response.ApiResponse;
import com.familyleague.result.dto.PublishFinalStandingsRequest;
import com.familyleague.result.dto.PublishMatchResultRequest;
import com.familyleague.result.service.ResultService;

import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/admin")
@Tag(name = "8. Result (Admin)", description = "Publish match results, final standings, close season — ADMIN only")
@PreAuthorize("hasRole('ADMIN')")
public class ResultController {

	private final ResultService resultService;

	public ResultController(ResultService resultService) {
		this.resultService = resultService;
	}

	@PostMapping("/matches/{matchId}/results")
	public ResponseEntity<ApiResponse<Void>> publishMatchResult(
			@PathVariable Long matchId,
			@Valid @RequestBody PublishMatchResultRequest request,
			@AuthenticationPrincipal UserDetails userDetails) {
		resultService.publishMatchResult(matchId, request, userDetails.getUsername());
		return ResponseEntity.ok(ApiResponse.ok("Match result published and scoring triggered.", null));
	}

	@PostMapping("/seasons/{seasonId}/final-standings")
	public ResponseEntity<ApiResponse<Void>> publishFinalStandings(
			@PathVariable Long seasonId,
			@Valid @RequestBody PublishFinalStandingsRequest request,
			@AuthenticationPrincipal UserDetails userDetails) {
		resultService.publishFinalStandings(seasonId, request, userDetails.getUsername());
		return ResponseEntity.ok(ApiResponse.ok("Final standings published and ranking scoring triggered.", null));
	}

	@PostMapping("/seasons/{seasonId}/close")
	public ResponseEntity<ApiResponse<Void>> closeSeason(
			@PathVariable Long seasonId,
			@AuthenticationPrincipal UserDetails userDetails) {
		resultService.closeSeason(seasonId, userDetails.getUsername());
		return ResponseEntity.ok(ApiResponse.ok("Season closed successfully.", null));
	}
}
