package com.familyleague.match.dto;

import java.time.Instant;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

public class CreateMatchRequest {

	@NotNull(message = "Season id is required.")
	private Long seasonId;

	@NotNull(message = "Match number is required.")
	@Positive(message = "Match number must be positive.")
	private Integer matchNumber;

	@NotNull(message = "Team A id is required.")
	private Long teamAId;

	@NotNull(message = "Team B id is required.")
	private Long teamBId;

	@Size(max = 150, message = "Venue must not exceed 150 characters.")
	private String venue;

	@NotNull(message = "Start time is required.")
	private Instant startTime;

	public Long getSeasonId() { return seasonId; }
	public void setSeasonId(Long seasonId) { this.seasonId = seasonId; }

	public Integer getMatchNumber() { return matchNumber; }
	public void setMatchNumber(Integer matchNumber) { this.matchNumber = matchNumber; }

	public Long getTeamAId() { return teamAId; }
	public void setTeamAId(Long teamAId) { this.teamAId = teamAId; }

	public Long getTeamBId() { return teamBId; }
	public void setTeamBId(Long teamBId) { this.teamBId = teamBId; }

	public String getVenue() { return venue; }
	public void setVenue(String venue) { this.venue = venue; }

	public Instant getStartTime() { return startTime; }
	public void setStartTime(Instant startTime) { this.startTime = startTime; }
}
