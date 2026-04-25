package com.familyleague.leaderboard.controller;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.familyleague.common.exception.ResourceNotFoundException;
import com.familyleague.common.response.ApiResponse;
import com.familyleague.leaderboard.dto.LeaderboardResponse;
import com.familyleague.leaderboard.dto.LeaderboardResponse.EntryResponse;
import com.familyleague.leaderboard.entity.Leaderboard;
import com.familyleague.leaderboard.entity.LeaderboardEntry;
import com.familyleague.leaderboard.repository.LeaderboardEntryRepository;
import com.familyleague.leaderboard.repository.LeaderboardRepository;
import com.familyleague.season.entity.Season;
import com.familyleague.season.repository.SeasonRepository;

import io.swagger.v3.oas.annotations.tags.Tag;

@RestController
@RequestMapping("/api")
@Tag(name = "9. Leaderboard", description = "Season leaderboard — all authenticated users")
public class LeaderboardController {

	private final LeaderboardRepository leaderboardRepository;
	private final LeaderboardEntryRepository leaderboardEntryRepository;
	private final SeasonRepository seasonRepository;

	public LeaderboardController(LeaderboardRepository leaderboardRepository,
			LeaderboardEntryRepository leaderboardEntryRepository,
			SeasonRepository seasonRepository) {
		this.leaderboardRepository = leaderboardRepository;
		this.leaderboardEntryRepository = leaderboardEntryRepository;
		this.seasonRepository = seasonRepository;
	}

	@GetMapping("/seasons/{seasonId}/leaderboard")
	public ResponseEntity<ApiResponse<LeaderboardResponse>> getLeaderboard(@PathVariable Long seasonId) {
		Season season = seasonRepository.findById(seasonId)
				.orElseThrow(() -> new ResourceNotFoundException("Season", "id", seasonId));

		Leaderboard leaderboard = leaderboardRepository.findTopBySeasonOrderByCalculatedAtDesc(season)
				.orElseThrow(() -> new ResourceNotFoundException("Leaderboard not yet calculated for season " + seasonId));

		List<LeaderboardEntry> entries = leaderboardEntryRepository.findByLeaderboardOrderByRankAsc(leaderboard);
		List<EntryResponse> entryResponses = entries.stream()
				.map(e -> new EntryResponse(e.getUser().getId(), e.getUser().getDisplayName(),
						e.getTotalPoints(), e.getRank()))
				.toList();

		return ResponseEntity.ok(ApiResponse.ok(new LeaderboardResponse(
				leaderboard.getId(), season.getId(), season.getSeasonName(),
				leaderboard.getCalculatedAt(), entryResponses)));
	}
}
