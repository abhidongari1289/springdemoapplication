package com.familyleague.prediction.dto;

import java.util.List;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;

public class SubmitMatchPredictionRequest {

	@NotEmpty(message = "At least one prediction item is required.")
	@Valid
	private List<MatchPredictionItemRequest> items;

	public List<MatchPredictionItemRequest> getItems() { return items; }
	public void setItems(List<MatchPredictionItemRequest> items) { this.items = items; }

	public static class MatchPredictionItemRequest {

		private String predictionTypeCode;
		private Long predictedTeamId;
		private Long predictedPlayerId;
		private String predictedValue;

		public String getPredictionTypeCode() { return predictionTypeCode; }
		public void setPredictionTypeCode(String predictionTypeCode) { this.predictionTypeCode = predictionTypeCode; }

		public Long getPredictedTeamId() { return predictedTeamId; }
		public void setPredictedTeamId(Long predictedTeamId) { this.predictedTeamId = predictedTeamId; }

		public Long getPredictedPlayerId() { return predictedPlayerId; }
		public void setPredictedPlayerId(Long predictedPlayerId) { this.predictedPlayerId = predictedPlayerId; }

		public String getPredictedValue() { return predictedValue; }
		public void setPredictedValue(String predictedValue) { this.predictedValue = predictedValue; }
	}
}
