package com.familyleague.league.controller;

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
import com.familyleague.league.dto.CreateLeagueRequest;
import com.familyleague.league.dto.LeagueResponse;
import com.familyleague.league.service.LeagueService;

import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/api")
@Tag(name = "2. League (Admin)", description = "League setup — ADMIN only")
public class LeagueController {

	private final LeagueService leagueService;

	public LeagueController(LeagueService leagueService) {
		this.leagueService = leagueService;
	}

	@PostMapping("/admin/leagues")
	@PreAuthorize("hasRole('ADMIN')")
	public ResponseEntity<ApiResponse<LeagueResponse>> create(@Valid @RequestBody CreateLeagueRequest request) {
		return ResponseEntity.status(HttpStatus.CREATED)
				.body(ApiResponse.ok("League created.", leagueService.create(request)));
	}

	@GetMapping("/admin/leagues")
	@PreAuthorize("hasRole('ADMIN')")
	public ResponseEntity<ApiResponse<List<LeagueResponse>>> findAll() {
		return ResponseEntity.ok(ApiResponse.ok(leagueService.findAll()));
	}

	@GetMapping("/admin/leagues/{id}")
	@PreAuthorize("hasRole('ADMIN')")
	public ResponseEntity<ApiResponse<LeagueResponse>> findById(@PathVariable Long id) {
		return ResponseEntity.ok(ApiResponse.ok(leagueService.findById(id)));
	}
}
