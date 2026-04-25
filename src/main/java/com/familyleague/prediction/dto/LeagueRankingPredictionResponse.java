package com.familyleague.prediction.dto;

import java.time.Instant;
import java.util.List;

import com.familyleague.prediction.entity.LeagueRankingPrediction;
import com.familyleague.prediction.entity.LeagueRankingPredictionEntry;

public class LeagueRankingPredictionResponse {

	private Long id;
	private Long seasonId;
	private String seasonName;
	private Long userId;
	private String userDisplayName;
	private Instant submittedAt;
	private List<EntryResponse> entries;

	public static LeagueRankingPredictionResponse from(LeagueRankingPrediction p,
			List<LeagueRankingPredictionEntry> entries) {
		LeagueRankingPredictionResponse r = new LeagueRankingPredictionResponse();
		r.id = p.getId();
		r.seasonId = p.getSeason().getId();
		r.seasonName = p.getSeason().getSeasonName();
		r.userId = p.getUser().getId();
		r.userDisplayName = p.getUser().getDisplayName();
		r.submittedAt = p.getSubmittedAt();
		r.entries = entries.stream().map(EntryResponse::from).toList();
		return r;
	}

	public Long getId() { return id; }
	public Long getSeasonId() { return seasonId; }
	public String getSeasonName() { return seasonName; }
	public Long getUserId() { return userId; }
	public String getUserDisplayName() { return userDisplayName; }
	public Instant getSubmittedAt() { return submittedAt; }
	public List<EntryResponse> getEntries() { return entries; }

	public static class EntryResponse {
		private Long teamId;
		private String teamName;
		private Integer predictedRank;

		public static EntryResponse from(LeagueRankingPredictionEntry e) {
			EntryResponse r = new EntryResponse();
			r.teamId = e.getTeam().getId();
			r.teamName = e.getTeam().getTeamName();
			r.predictedRank = e.getPredictedRank();
			return r;
		}

		public Long getTeamId() { return teamId; }
		public String getTeamName() { return teamName; }
		public Integer getPredictedRank() { return predictedRank; }
	}
}
