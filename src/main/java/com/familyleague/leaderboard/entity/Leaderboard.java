package com.familyleague.leaderboard.entity;

import java.time.Instant;

import com.familyleague.common.audit.AuditableEntity;
import com.familyleague.season.entity.Season;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

@Entity
@Table(name = "leaderboard")
public class Leaderboard extends AuditableEntity {

	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "season_id", nullable = false)
	private Season season;

	@Column(name = "calculated_at", nullable = false)
	private Instant calculatedAt;

	@Column(name = "calculation_status", length = 50)
	private String calculationStatus;

	public Leaderboard() {}

	public Leaderboard(Season season) {
		this.season = season;
		this.calculatedAt = Instant.now();
		this.calculationStatus = "COMPLETED";
	}

	public Season getSeason() { return season; }
	public void setSeason(Season season) { this.season = season; }

	public Instant getCalculatedAt() { return calculatedAt; }
	public void setCalculatedAt(Instant calculatedAt) { this.calculatedAt = calculatedAt; }

	public String getCalculationStatus() { return calculationStatus; }
	public void setCalculationStatus(String calculationStatus) { this.calculationStatus = calculationStatus; }
}
