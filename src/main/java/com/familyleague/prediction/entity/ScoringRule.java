package com.familyleague.prediction.entity;

import com.familyleague.common.audit.AuditableEntity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;

@Entity
@Table(name = "scoring_rule", uniqueConstraints = @UniqueConstraint(name = "uk_scoring_rule_type_evaluator", columnNames = {
		"prediction_type_id", "evaluator_code" }))
public class ScoringRule extends AuditableEntity {

	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "prediction_type_id", nullable = false)
	private PredictionType predictionType;

	@Column(name = "evaluator_code", nullable = false, length = 100)
	private String evaluatorCode;

	@Column(name = "points", nullable = false)
	private Integer points;

	@Column(name = "active", nullable = false)
	private boolean active = true;

	public ScoringRule() {
	}

	public ScoringRule(PredictionType predictionType, String evaluatorCode, Integer points) {
		this.predictionType = predictionType;
		this.evaluatorCode = evaluatorCode;
		this.points = points;
		this.active = true;
	}

	public PredictionType getPredictionType() {
		return predictionType;
	}

	public void setPredictionType(PredictionType predictionType) {
		this.predictionType = predictionType;
	}

	public String getEvaluatorCode() {
		return evaluatorCode;
	}

	public void setEvaluatorCode(String evaluatorCode) {
		this.evaluatorCode = evaluatorCode;
	}

	public Integer getPoints() {
		return points;
	}

	public void setPoints(Integer points) {
		this.points = points;
	}

	public boolean isActive() {
		return active;
	}

	public void setActive(boolean active) {
		this.active = active;
	}
}
