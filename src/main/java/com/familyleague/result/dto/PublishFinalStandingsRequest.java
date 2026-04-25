package com.familyleague.result.dto;

import java.util.List;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;

public class PublishFinalStandingsRequest {

	@NotEmpty(message = "Final standings must not be empty.")
	@Valid
	private List<StandingEntry> standings;

	public List<StandingEntry> getStandings() { return standings; }
	public void setStandings(List<StandingEntry> standings) { this.standings = standings; }

	public static class StandingEntry {
		private Long teamId;
		private Integer finalRank;

		public Long getTeamId() { return teamId; }
		public void setTeamId(Long teamId) { this.teamId = teamId; }

		public Integer getFinalRank() { return finalRank; }
		public void setFinalRank(Integer finalRank) { this.finalRank = finalRank; }
	}
}
