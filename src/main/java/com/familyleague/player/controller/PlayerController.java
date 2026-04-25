package com.familyleague.player.controller;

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
import com.familyleague.player.dto.AddPlayerToTeamRequest;
import com.familyleague.player.dto.CreatePlayerRequest;
import com.familyleague.player.dto.PlayerResponse;
import com.familyleague.player.dto.TeamPlayerResponse;
import com.familyleague.player.service.PlayerService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/api")
@Tag(name = "5. Player (Admin + User)", description = "Player creation and team assignment (ADMIN), listing (all users)")
public class PlayerController {

	private final PlayerService playerService;

	public PlayerController(PlayerService playerService) {
		this.playerService = playerService;
	}

	@PostMapping("/admin/players")
	@PreAuthorize("hasRole('ADMIN')")
	@Operation(summary = "Create a single player")
	public ResponseEntity<ApiResponse<PlayerResponse>> create(@Valid @RequestBody CreatePlayerRequest request) {
		return ResponseEntity.status(HttpStatus.CREATED)
				.body(ApiResponse.ok("Player created.", playerService.create(request)));
	}

	@PostMapping("/admin/players/bulk")
	@PreAuthorize("hasRole('ADMIN')")
	@Operation(summary = "Create multiple players at once (send an array of player objects)")
	public ResponseEntity<ApiResponse<List<PlayerResponse>>> createBulk(
			@RequestBody List<CreatePlayerRequest> requests) {
		return ResponseEntity.status(HttpStatus.CREATED)
				.body(ApiResponse.ok("Players created.", playerService.createBulk(requests)));
	}

	@GetMapping("/admin/players")
	@PreAuthorize("hasRole('ADMIN')")
	public ResponseEntity<ApiResponse<List<PlayerResponse>>> findAll() {
		return ResponseEntity.ok(ApiResponse.ok(playerService.findAll()));
	}

	@PostMapping("/admin/seasons/{seasonId}/teams/{teamId}/players")
	@PreAuthorize("hasRole('ADMIN')")
	@Operation(summary = "Add a single player to a team in a season")
	public ResponseEntity<ApiResponse<TeamPlayerResponse>> addToTeam(
			@PathVariable Long seasonId,
			@PathVariable Long teamId,
			@Valid @RequestBody AddPlayerToTeamRequest request) {
		return ResponseEntity.status(HttpStatus.CREATED)
				.body(ApiResponse.ok("Player added to team.", playerService.addToTeam(seasonId, teamId, request)));
	}

	@PostMapping("/admin/seasons/{seasonId}/teams/{teamId}/players/bulk")
	@PreAuthorize("hasRole('ADMIN')")
	@Operation(summary = "Add multiple players to a team at once (send array of playerIds)")
	public ResponseEntity<ApiResponse<List<TeamPlayerResponse>>> addToTeamBulk(
			@PathVariable Long seasonId,
			@PathVariable Long teamId,
			@RequestBody List<AddPlayerToTeamRequest> requests) {
		return ResponseEntity.status(HttpStatus.CREATED)
				.body(ApiResponse.ok("Players added to team.", playerService.addToTeamBulk(seasonId, teamId, requests)));
	}

	@GetMapping("/seasons/{seasonId}/teams/{teamId}/players")
	public ResponseEntity<ApiResponse<List<TeamPlayerResponse>>> findTeamPlayers(
			@PathVariable Long seasonId,
			@PathVariable Long teamId) {
		return ResponseEntity.ok(ApiResponse.ok(playerService.findTeamPlayers(seasonId, teamId)));
	}
}
