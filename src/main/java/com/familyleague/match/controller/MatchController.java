package com.familyleague.match.controller;

import java.util.List;

import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.familyleague.common.response.ApiResponse;
import com.familyleague.common.response.PagedResponse;
import com.familyleague.match.dto.CreateMatchRequest;
import com.familyleague.match.dto.MatchResponse;
import com.familyleague.match.service.MatchService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/api")
@Tag(name = "6. Match (Admin + User)", description = "Match scheduling (ADMIN) and listing (all users)")
public class MatchController {

	private final MatchService matchService;

	public MatchController(MatchService matchService) {
		this.matchService = matchService;
	}

	@PostMapping("/admin/seasons/{seasonId}/matches")
	@PreAuthorize("hasRole('ADMIN')")
	@Operation(summary = "Schedule a single match (ADMIN)")
	public ResponseEntity<ApiResponse<MatchResponse>> createForSeason(
			@PathVariable Long seasonId,
			@Valid @RequestBody CreateMatchRequest request) {
		request.setSeasonId(seasonId);
		return ResponseEntity.status(HttpStatus.CREATED)
				.body(ApiResponse.ok("Match created.", matchService.create(request)));
	}

	@PostMapping("/admin/seasons/{seasonId}/matches/bulk")
	@PreAuthorize("hasRole('ADMIN')")
	@Operation(summary = "Schedule multiple matches at once (ADMIN) — send an array")
	public ResponseEntity<ApiResponse<List<MatchResponse>>> createBulkForSeason(
			@PathVariable Long seasonId,
			@RequestBody List<CreateMatchRequest> requests) {
		requests.forEach(r -> r.setSeasonId(seasonId));
		return ResponseEntity.status(HttpStatus.CREATED)
				.body(ApiResponse.ok("Matches created.", matchService.createBulk(requests)));
	}

	@PostMapping("/admin/matches")
	@PreAuthorize("hasRole('ADMIN')")
	@Operation(summary = "Create a match (ADMIN) — seasonId must be in the request body")
	public ResponseEntity<ApiResponse<MatchResponse>> create(@Valid @RequestBody CreateMatchRequest request) {
		return ResponseEntity.status(HttpStatus.CREATED)
				.body(ApiResponse.ok("Match created.", matchService.create(request)));
	}

	@GetMapping("/seasons/{seasonId}/matches")
	@Operation(summary = "List matches for a season",
		description = "Leave page blank for full list. Add page=0 and size=10 for pagination.")
	public ResponseEntity<?> findBySeason(
			@PathVariable Long seasonId,
			@Parameter(description = "Page number (0-based). Leave blank for full list.", example = "0")
			@RequestParam(required = false) Integer page,
			@Parameter(hidden = true)
			@PageableDefault(size = 50, sort = "matchNumber") Pageable pageable) {
		if (page != null) {
			return ResponseEntity.ok(ApiResponse.ok(PagedResponse.of(matchService.findBySeason(seasonId, pageable))));
		}
		return ResponseEntity.ok(ApiResponse.ok(matchService.findBySeason(seasonId)));
	}

	@GetMapping("/matches/{id}")
	@Operation(summary = "Get match by ID")
	public ResponseEntity<ApiResponse<MatchResponse>> findById(@PathVariable Long id) {
		return ResponseEntity.ok(ApiResponse.ok(matchService.findById(id)));
	}
}
