package com.familyleague.result.entity;

import java.time.Instant;

import com.familyleague.common.audit.AuditableEntity;
import com.familyleague.season.entity.Season;
import com.familyleague.team.entity.Team;
import com.familyleague.user.entity.AppUser;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;

@Entity
@Table(name = "season_final_standing", uniqueConstraints = @UniqueConstraint(
		name = "uk_season_final_standing_season_team", columnNames = { "season_id", "team_id" }))
public class SeasonFinalStanding extends AuditableEntity {

	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "season_id", nullable = false)
	private Season season;

	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "team_id", nullable = false)
	private Team team;

	@Column(name = "final_rank", nullable = false)
	private Integer finalRank;

	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "published_by")
	private AppUser publishedBy;

	@Column(name = "published_at")
	private Instant publishedAt;

	public SeasonFinalStanding() {}

	public SeasonFinalStanding(Season season, Team team, Integer finalRank, AppUser publishedBy) {
		this.season = season;
		this.team = team;
		this.finalRank = finalRank;
		this.publishedBy = publishedBy;
		this.publishedAt = Instant.now();
	}

	public Season getSeason() { return season; }
	public void setSeason(Season season) { this.season = season; }

	public Team getTeam() { return team; }
	public void setTeam(Team team) { this.team = team; }

	public Integer getFinalRank() { return finalRank; }
	public void setFinalRank(Integer finalRank) { this.finalRank = finalRank; }

	public AppUser getPublishedBy() { return publishedBy; }
	public void setPublishedBy(AppUser publishedBy) { this.publishedBy = publishedBy; }

	public Instant getPublishedAt() { return publishedAt; }
	public void setPublishedAt(Instant publishedAt) { this.publishedAt = publishedAt; }
}
