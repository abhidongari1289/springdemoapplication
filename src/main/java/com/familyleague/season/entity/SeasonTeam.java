package com.familyleague.season.entity;

import com.familyleague.common.audit.AuditableEntity;
import com.familyleague.team.entity.Team;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;

@Entity
@Table(name = "season_team", uniqueConstraints = @UniqueConstraint(name = "uk_season_team_season_team", columnNames = {
		"season_id", "team_id" }))
public class SeasonTeam extends AuditableEntity {

	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "season_id", nullable = false)
	private Season season;

	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "team_id", nullable = false)
	private Team team;

	@Column(name = "seed_number")
	private Integer seedNumber;

	@Column(name = "active", nullable = false)
	private boolean active = true;

	public SeasonTeam() {
	}

	public SeasonTeam(Season season, Team team, Integer seedNumber) {
		this.season = season;
		this.team = team;
		this.seedNumber = seedNumber;
		this.active = true;
	}

	public Season getSeason() {
		return season;
	}

	public void setSeason(Season season) {
		this.season = season;
	}

	public Team getTeam() {
		return team;
	}

	public void setTeam(Team team) {
		this.team = team;
	}

	public Integer getSeedNumber() {
		return seedNumber;
	}

	public void setSeedNumber(Integer seedNumber) {
		this.seedNumber = seedNumber;
	}

	public boolean isActive() {
		return active;
	}

	public void setActive(boolean active) {
		this.active = active;
	}
}
