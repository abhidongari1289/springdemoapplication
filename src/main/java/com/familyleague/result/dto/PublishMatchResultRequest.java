package com.familyleague.result.dto;

import java.util.List;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;

public class PublishMatchResultRequest {

	@NotEmpty(message = "At least one result item is required.")
	@Valid
	private List<ResultItemRequest> items;

	public List<ResultItemRequest> getItems() { return items; }
	public void setItems(List<ResultItemRequest> items) { this.items = items; }

	public static class ResultItemRequest {
		private String predictionTypeCode;
		private Long resultTeamId;
		private Long resultPlayerId;
		private String resultValue;

		public String getPredictionTypeCode() { return predictionTypeCode; }
		public void setPredictionTypeCode(String predictionTypeCode) { this.predictionTypeCode = predictionTypeCode; }

		public Long getResultTeamId() { return resultTeamId; }
		public void setResultTeamId(Long resultTeamId) { this.resultTeamId = resultTeamId; }

		public Long getResultPlayerId() { return resultPlayerId; }
		public void setResultPlayerId(Long resultPlayerId) { this.resultPlayerId = resultPlayerId; }

		public String getResultValue() { return resultValue; }
		public void setResultValue(String resultValue) { this.resultValue = resultValue; }
	}
}
