package com.familyleague.prediction.dto;

import java.time.Instant;
import java.util.List;

import com.familyleague.prediction.entity.MatchPrediction;
import com.familyleague.prediction.entity.MatchPredictionItem;

public class MatchPredictionResponse {

	private Long id;
	private Long matchId;
	private Long userId;
	private String userDisplayName;
	private Instant submittedAt;
	private List<ItemResponse> items;

	public static MatchPredictionResponse from(MatchPrediction mp, List<MatchPredictionItem> items) {
		MatchPredictionResponse r = new MatchPredictionResponse();
		r.id = mp.getId();
		r.matchId = mp.getMatch().getId();
		r.userId = mp.getUser().getId();
		r.userDisplayName = mp.getUser().getDisplayName();
		r.submittedAt = mp.getSubmittedAt();
		r.items = items.stream().map(ItemResponse::from).toList();
		return r;
	}

	public Long getId() { return id; }
	public Long getMatchId() { return matchId; }
	public Long getUserId() { return userId; }
	public String getUserDisplayName() { return userDisplayName; }
	public Instant getSubmittedAt() { return submittedAt; }
	public List<ItemResponse> getItems() { return items; }

	public static class ItemResponse {
		private String predictionTypeCode;
		private String predictionTypeName;
		private Long predictedTeamId;
		private String predictedTeamName;
		private Long predictedPlayerId;
		private String predictedPlayerName;
		private String predictedValue;

		public static ItemResponse from(MatchPredictionItem item) {
			ItemResponse r = new ItemResponse();
			r.predictionTypeCode = item.getPredictionType().getCode();
			r.predictionTypeName = item.getPredictionType().getName();
			if (item.getPredictedTeam() != null) {
				r.predictedTeamId = item.getPredictedTeam().getId();
				r.predictedTeamName = item.getPredictedTeam().getTeamName();
			}
			if (item.getPredictedPlayer() != null) {
				r.predictedPlayerId = item.getPredictedPlayer().getId();
				r.predictedPlayerName = item.getPredictedPlayer().getPlayerName();
			}
			r.predictedValue = item.getPredictedValue();
			return r;
		}

		public String getPredictionTypeCode() { return predictionTypeCode; }
		public String getPredictionTypeName() { return predictionTypeName; }
		public Long getPredictedTeamId() { return predictedTeamId; }
		public String getPredictedTeamName() { return predictedTeamName; }
		public Long getPredictedPlayerId() { return predictedPlayerId; }
		public String getPredictedPlayerName() { return predictedPlayerName; }
		public String getPredictedValue() { return predictedValue; }
	}
}
