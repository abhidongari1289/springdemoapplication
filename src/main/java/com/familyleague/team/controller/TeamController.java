package com.familyleague.team.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.familyleague.common.response.ApiResponse;
import com.familyleague.team.dto.AddTeamToSeasonRequest;
import com.familyleague.team.dto.CreateTeamRequest;
import com.familyleague.team.dto.SeasonTeamResponse;
import com.familyleague.team.dto.TeamResponse;
import com.familyleague.team.service.TeamService;

import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/api")
@Tag(name = "4. Team (Admin + User)", description = "Team creation and season assignment (ADMIN), listing (all users)")
public class TeamController {

	private final TeamService teamService;

	public TeamController(TeamService teamService) {
		this.teamService = teamService;
	}

	@PostMapping("/admin/teams")
	@PreAuthorize("hasRole('ADMIN')")
	public ResponseEntity<ApiResponse<TeamResponse>> create(@Valid @RequestBody CreateTeamRequest request) {
		return ResponseEntity.status(HttpStatus.CREATED)
				.body(ApiResponse.ok("Team created.", teamService.create(request)));
	}

	@GetMapping("/admin/teams")
	@PreAuthorize("hasRole('ADMIN')")
	public ResponseEntity<ApiResponse<List<TeamResponse>>> findAll() {
		return ResponseEntity.ok(ApiResponse.ok(teamService.findAll()));
	}

	@PostMapping("/admin/seasons/{seasonId}/teams")
	@PreAuthorize("hasRole('ADMIN')")
	public ResponseEntity<ApiResponse<SeasonTeamResponse>> addToSeason(
			@PathVariable Long seasonId,
			@Valid @RequestBody AddTeamToSeasonRequest request) {
		return ResponseEntity.status(HttpStatus.CREATED)
				.body(ApiResponse.ok("Team added to season.", teamService.addToSeason(seasonId, request)));
	}

	@GetMapping("/seasons/{seasonId}/teams")
	public ResponseEntity<ApiResponse<List<SeasonTeamResponse>>> findSeasonTeams(@PathVariable Long seasonId) {
		return ResponseEntity.ok(ApiResponse.ok(teamService.findSeasonTeams(seasonId)));
	}
}
