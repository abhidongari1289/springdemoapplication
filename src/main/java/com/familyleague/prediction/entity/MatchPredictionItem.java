package com.familyleague.prediction.entity;

import com.familyleague.common.audit.AuditableEntity;
import com.familyleague.player.entity.Player;
import com.familyleague.team.entity.Team;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;

@Entity
@Table(name = "match_prediction_item", uniqueConstraints = @UniqueConstraint(
		name = "uk_match_prediction_item_pred_type", columnNames = { "match_prediction_id", "prediction_type_id" }))
public class MatchPredictionItem extends AuditableEntity {

	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "match_prediction_id", nullable = false)
	private MatchPrediction matchPrediction;

	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "prediction_type_id", nullable = false)
	private PredictionType predictionType;

	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "predicted_team_id")
	private Team predictedTeam;

	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "predicted_player_id")
	private Player predictedPlayer;

	// Used for TIE / NO_RESULT or other free-value predictions
	@Column(name = "predicted_value", length = 100)
	private String predictedValue;

	public MatchPredictionItem() {}

	public MatchPrediction getMatchPrediction() { return matchPrediction; }
	public void setMatchPrediction(MatchPrediction matchPrediction) { this.matchPrediction = matchPrediction; }

	public PredictionType getPredictionType() { return predictionType; }
	public void setPredictionType(PredictionType predictionType) { this.predictionType = predictionType; }

	public Team getPredictedTeam() { return predictedTeam; }
	public void setPredictedTeam(Team predictedTeam) { this.predictedTeam = predictedTeam; }

	public Player getPredictedPlayer() { return predictedPlayer; }
	public void setPredictedPlayer(Player predictedPlayer) { this.predictedPlayer = predictedPlayer; }

	public String getPredictedValue() { return predictedValue; }
	public void setPredictedValue(String predictedValue) { this.predictedValue = predictedValue; }
}
