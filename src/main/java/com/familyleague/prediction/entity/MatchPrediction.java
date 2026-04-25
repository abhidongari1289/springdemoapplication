package com.familyleague.prediction.entity;

import java.time.Instant;

import com.familyleague.common.audit.AuditableEntity;
import com.familyleague.match.entity.LeagueMatch;
import com.familyleague.user.entity.AppUser;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;

@Entity
@Table(name = "match_prediction", uniqueConstraints = @UniqueConstraint(
		name = "uk_match_prediction_match_user", columnNames = { "match_id", "user_id" }))
public class MatchPrediction extends AuditableEntity {

	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "match_id", nullable = false)
	private LeagueMatch match;

	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "user_id", nullable = false)
	private AppUser user;

	@Column(name = "submitted_at")
	private Instant submittedAt;

	@Column(name = "locked_at")
	private Instant lockedAt;

	public MatchPrediction() {}

	public MatchPrediction(LeagueMatch match, AppUser user) {
		this.match = match;
		this.user = user;
		this.submittedAt = Instant.now();
	}

	public LeagueMatch getMatch() { return match; }
	public void setMatch(LeagueMatch match) { this.match = match; }

	public AppUser getUser() { return user; }
	public void setUser(AppUser user) { this.user = user; }

	public Instant getSubmittedAt() { return submittedAt; }
	public void setSubmittedAt(Instant submittedAt) { this.submittedAt = submittedAt; }

	public Instant getLockedAt() { return lockedAt; }
	public void setLockedAt(Instant lockedAt) { this.lockedAt = lockedAt; }
}
