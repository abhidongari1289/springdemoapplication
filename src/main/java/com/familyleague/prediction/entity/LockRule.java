package com.familyleague.prediction.entity;

import com.familyleague.common.audit.AuditableEntity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

@Entity
@Table(name = "lock_rule")
public class LockRule extends AuditableEntity {

	@Column(name = "prediction_scope", nullable = false, length = 50)
	private String predictionScope;

	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "prediction_type_id")
	private PredictionType predictionType;

	@Column(name = "closes_before_minutes", nullable = false)
	private Integer closesBeforeMinutes;

	@Column(name = "active", nullable = false)
	private boolean active = true;

	public LockRule() {
	}

	public LockRule(String predictionScope, PredictionType predictionType, Integer closesBeforeMinutes) {
		this.predictionScope = predictionScope;
		this.predictionType = predictionType;
		this.closesBeforeMinutes = closesBeforeMinutes;
		this.active = true;
	}

	public String getPredictionScope() {
		return predictionScope;
	}

	public void setPredictionScope(String predictionScope) {
		this.predictionScope = predictionScope;
	}

	public PredictionType getPredictionType() {
		return predictionType;
	}

	public void setPredictionType(PredictionType predictionType) {
		this.predictionType = predictionType;
	}

	public Integer getClosesBeforeMinutes() {
		return closesBeforeMinutes;
	}

	public void setClosesBeforeMinutes(Integer closesBeforeMinutes) {
		this.closesBeforeMinutes = closesBeforeMinutes;
	}

	public boolean isActive() {
		return active;
	}

	public void setActive(boolean active) {
		this.active = active;
	}
}
