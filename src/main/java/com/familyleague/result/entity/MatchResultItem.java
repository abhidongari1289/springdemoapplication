package com.familyleague.result.entity;

import com.familyleague.common.audit.AuditableEntity;
import com.familyleague.player.entity.Player;
import com.familyleague.prediction.entity.PredictionType;
import com.familyleague.team.entity.Team;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;

@Entity
@Table(name = "match_result_item", uniqueConstraints = @UniqueConstraint(
		name = "uk_match_result_item_result_type", columnNames = { "match_result_id", "prediction_type_id" }))
public class MatchResultItem extends AuditableEntity {

	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "match_result_id", nullable = false)
	private MatchResult matchResult;

	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "prediction_type_id", nullable = false)
	private PredictionType predictionType;

	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "result_team_id")
	private Team resultTeam;

	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "result_player_id")
	private Player resultPlayer;

	@Column(name = "result_value", length = 100)
	private String resultValue;

	public MatchResultItem() {}

	public MatchResult getMatchResult() { return matchResult; }
	public void setMatchResult(MatchResult matchResult) { this.matchResult = matchResult; }

	public PredictionType getPredictionType() { return predictionType; }
	public void setPredictionType(PredictionType predictionType) { this.predictionType = predictionType; }

	public Team getResultTeam() { return resultTeam; }
	public void setResultTeam(Team resultTeam) { this.resultTeam = resultTeam; }

	public Player getResultPlayer() { return resultPlayer; }
	public void setResultPlayer(Player resultPlayer) { this.resultPlayer = resultPlayer; }

	public String getResultValue() { return resultValue; }
	public void setResultValue(String resultValue) { this.resultValue = resultValue; }
}
