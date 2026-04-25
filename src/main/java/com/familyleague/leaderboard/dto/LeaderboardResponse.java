package com.familyleague.leaderboard.dto;

import java.time.Instant;
import java.util.List;

public class LeaderboardResponse {

	private Long leaderboardId;
	private Long seasonId;
	private String seasonName;
	private Instant calculatedAt;
	private List<EntryResponse> entries;

	public LeaderboardResponse(Long leaderboardId, Long seasonId, String seasonName,
			Instant calculatedAt, List<EntryResponse> entries) {
		this.leaderboardId = leaderboardId;
		this.seasonId = seasonId;
		this.seasonName = seasonName;
		this.calculatedAt = calculatedAt;
		this.entries = entries;
	}

	public Long getLeaderboardId() { return leaderboardId; }
	public Long getSeasonId() { return seasonId; }
	public String getSeasonName() { return seasonName; }
	public Instant getCalculatedAt() { return calculatedAt; }
	public List<EntryResponse> getEntries() { return entries; }

	public static class EntryResponse {
		private Long userId;
		private String displayName;
		private Integer totalPoints;
		private Integer rank;

		public EntryResponse(Long userId, String displayName, Integer totalPoints, Integer rank) {
			this.userId = userId;
			this.displayName = displayName;
			this.totalPoints = totalPoints;
			this.rank = rank;
		}

		public Long getUserId() { return userId; }
		public String getDisplayName() { return displayName; }
		public Integer getTotalPoints() { return totalPoints; }
		public Integer getRank() { return rank; }
	}
}
