package com.familyleague.result.entity;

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
@Table(name = "match_result", uniqueConstraints = @UniqueConstraint(
		name = "uk_match_result_match", columnNames = "match_id"))
public class MatchResult extends AuditableEntity {

	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "match_id", nullable = false)
	private LeagueMatch match;

	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "published_by")
	private AppUser publishedBy;

	@Column(name = "published_at")
	private Instant publishedAt;

	public MatchResult() {}

	public MatchResult(LeagueMatch match, AppUser publishedBy) {
		this.match = match;
		this.publishedBy = publishedBy;
		this.publishedAt = Instant.now();
	}

	public LeagueMatch getMatch() { return match; }
	public void setMatch(LeagueMatch match) { this.match = match; }

	public AppUser getPublishedBy() { return publishedBy; }
	public void setPublishedBy(AppUser publishedBy) { this.publishedBy = publishedBy; }

	public Instant getPublishedAt() { return publishedAt; }
	public void setPublishedAt(Instant publishedAt) { this.publishedAt = publishedAt; }
}
