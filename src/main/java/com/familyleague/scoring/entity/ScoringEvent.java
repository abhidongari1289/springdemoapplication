package com.familyleague.scoring.entity;

import java.time.Instant;

import com.familyleague.common.audit.AuditableEntity;
import com.familyleague.prediction.entity.PredictionType;
import com.familyleague.season.entity.Season;
import com.familyleague.user.entity.AppUser;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

@Entity
@Table(name = "scoring_event")
public class ScoringEvent extends AuditableEntity {

	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "season_id", nullable = false)
	private Season season;

	@Column(name = "match_id")
	private Long matchId;

	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "user_id", nullable = false)
	private AppUser user;

	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "prediction_type_id")
	private PredictionType predictionType;

	@Column(name = "source_prediction_id")
	private Long sourcePredictionId;

	@Column(name = "points_awarded", nullable = false)
	private Integer pointsAwarded;

	@Column(name = "reason", length = 250)
	private String reason;

	@Column(name = "calculated_at", nullable = false)
	private Instant calculatedAt;

	public ScoringEvent() {}

	public Season getSeason() { return season; }
	public void setSeason(Season season) { this.season = season; }

	public Long getMatchId() { return matchId; }
	public void setMatchId(Long matchId) { this.matchId = matchId; }

	public AppUser getUser() { return user; }
	public void setUser(AppUser user) { this.user = user; }

	public PredictionType getPredictionType() { return predictionType; }
	public void setPredictionType(PredictionType predictionType) { this.predictionType = predictionType; }

	public Long getSourcePredictionId() { return sourcePredictionId; }
	public void setSourcePredictionId(Long sourcePredictionId) { this.sourcePredictionId = sourcePredictionId; }

	public Integer getPointsAwarded() { return pointsAwarded; }
	public void setPointsAwarded(Integer pointsAwarded) { this.pointsAwarded = pointsAwarded; }

	public String getReason() { return reason; }
	public void setReason(String reason) { this.reason = reason; }

	public Instant getCalculatedAt() { return calculatedAt; }
	public void setCalculatedAt(Instant calculatedAt) { this.calculatedAt = calculatedAt; }
}
