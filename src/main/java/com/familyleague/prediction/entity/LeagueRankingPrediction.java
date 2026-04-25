package com.familyleague.prediction.entity;

import java.time.Instant;

import com.familyleague.common.audit.AuditableEntity;
import com.familyleague.season.entity.Season;
import com.familyleague.user.entity.AppUser;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;

@Entity
@Table(name = "league_ranking_prediction", uniqueConstraints = @UniqueConstraint(
		name = "uk_league_ranking_prediction_season_user", columnNames = { "season_id", "user_id" }))
public class LeagueRankingPrediction extends AuditableEntity {

	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "season_id", nullable = false)
	private Season season;

	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "user_id", nullable = false)
	private AppUser user;

	@Column(name = "submitted_at")
	private Instant submittedAt;

	public LeagueRankingPrediction() {}

	public LeagueRankingPrediction(Season season, AppUser user) {
		this.season = season;
		this.user = user;
		this.submittedAt = Instant.now();
	}

	public Season getSeason() { return season; }
	public void setSeason(Season season) { this.season = season; }

	public AppUser getUser() { return user; }
	public void setUser(AppUser user) { this.user = user; }

	public Instant getSubmittedAt() { return submittedAt; }
	public void setSubmittedAt(Instant submittedAt) { this.submittedAt = submittedAt; }
}
