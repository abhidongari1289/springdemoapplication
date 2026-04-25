package com.familyleague.prediction.dto;

import java.util.List;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;

public class SubmitLeagueRankingPredictionRequest {

	@NotEmpty(message = "Ranking entries are required.")
	@Valid
	private List<RankEntry> entries;

	public List<RankEntry> getEntries() { return entries; }
	public void setEntries(List<RankEntry> entries) { this.entries = entries; }

	public static class RankEntry {
		private Long teamId;
		private Integer predictedRank;

		public Long getTeamId() { return teamId; }
		public void setTeamId(Long teamId) { this.teamId = teamId; }

		public Integer getPredictedRank() { return predictedRank; }
		public void setPredictedRank(Integer predictedRank) { this.predictedRank = predictedRank; }
	}
}
