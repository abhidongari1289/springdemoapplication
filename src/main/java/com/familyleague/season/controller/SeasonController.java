package com.familyleague.season.controller;

import java.util.List;

import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.familyleague.common.response.ApiResponse;
import com.familyleague.common.response.PagedResponse;
import com.familyleague.season.dto.CreateSeasonRequest;
import com.familyleague.season.dto.SeasonResponse;
import com.familyleague.season.service.SeasonService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/api")
@Tag(name = "3. Season (Admin + User)", description = "Season creation (ADMIN) and listing (all users)")
public class SeasonController {

	private final SeasonService seasonService;

	public SeasonController(SeasonService seasonService) {
		this.seasonService = seasonService;
	}

	@PostMapping("/admin/seasons")
	@PreAuthorize("hasRole('ADMIN')")
	@Operation(summary = "Create a season (ADMIN)")
	public ResponseEntity<ApiResponse<SeasonResponse>> create(@Valid @RequestBody CreateSeasonRequest request) {
		return ResponseEntity.status(HttpStatus.CREATED)
				.body(ApiResponse.ok("Season created.", seasonService.create(request)));
	}

	@GetMapping("/seasons")
	@Operation(summary = "List all seasons",
		description = "Without any parameters returns the full list. " +
			"For pagination add: page=0, size=10, sort=seasonYear (do NOT change the sort field — just leave it as seasonYear or blank it)")
	public ResponseEntity<?> findAll(
			@Parameter(description = "Page number (0-based). Leave blank for full list.", example = "0")
			@RequestParam(required = false) Integer page,
			@Parameter(hidden = true)
			@PageableDefault(size = 20, sort = "seasonYear") Pageable pageable) {
		if (page != null) {
			return ResponseEntity.ok(ApiResponse.ok(PagedResponse.of(seasonService.findAll(pageable))));
		}
		return ResponseEntity.ok(ApiResponse.ok(seasonService.findAll()));
	}

	@GetMapping("/seasons/{id}")
	@Operation(summary = "Get season by ID")
	public ResponseEntity<ApiResponse<SeasonResponse>> findById(@PathVariable Long id) {
		return ResponseEntity.ok(ApiResponse.ok(seasonService.findById(id)));
	}

	@PutMapping("/admin/seasons/{id}/close")
	@PreAuthorize("hasRole('ADMIN')")
	@Operation(summary = "Close a season permanently (ADMIN) — no further predictions or results can be submitted")
	public ResponseEntity<ApiResponse<SeasonResponse>> close(@PathVariable Long id) {
		return ResponseEntity.ok(ApiResponse.ok("Season closed.", seasonService.closeSeason(id)));
	}
}
