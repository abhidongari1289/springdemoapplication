package com.familyleague.player.entity;

import com.familyleague.common.audit.AuditableEntity;
import com.familyleague.season.entity.Season;
import com.familyleague.team.entity.Team;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;

@Entity
@Table(name = "team_player", uniqueConstraints = @UniqueConstraint(name = "uk_team_player_season_team_player", columnNames = {
		"season_id", "team_id", "player_id" }))
public class TeamPlayer extends AuditableEntity {

	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "season_id", nullable = false)
	private Season season;

	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "team_id", nullable = false)
	private Team team;

	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "player_id", nullable = false)
	private Player player;

	@Column(name = "jersey_number")
	private Integer jerseyNumber;

	@Column(name = "active", nullable = false)
	private boolean active = true;

	public TeamPlayer() {
	}

	public TeamPlayer(Season season, Team team, Player player, Integer jerseyNumber) {
		this.season = season;
		this.team = team;
		this.player = player;
		this.jerseyNumber = jerseyNumber;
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

	public Player getPlayer() {
		return player;
	}

	public void setPlayer(Player player) {
		this.player = player;
	}

	public Integer getJerseyNumber() {
		return jerseyNumber;
	}

	public void setJerseyNumber(Integer jerseyNumber) {
		this.jerseyNumber = jerseyNumber;
	}

	public boolean isActive() {
		return active;
	}

	public void setActive(boolean active) {
		this.active = active;
	}
}
