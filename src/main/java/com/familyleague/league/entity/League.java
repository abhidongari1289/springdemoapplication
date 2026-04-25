package com.familyleague.league.entity;

import com.familyleague.common.audit.AuditableEntity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;

@Entity
@Table(name = "league", uniqueConstraints = @UniqueConstraint(name = "uk_league_code", columnNames = "league_code"))
public class League extends AuditableEntity {

	@Column(name = "league_code", nullable = false, length = 100)
	private String leagueCode;

	@Column(name = "league_name", nullable = false, length = 150)
	private String leagueName;

	@Column(name = "description", length = 500)
	private String description;

	@Column(name = "active", nullable = false)
	private boolean active = true;

	public League() {
	}

	public League(String leagueCode, String leagueName, String description) {
		this.leagueCode = leagueCode;
		this.leagueName = leagueName;
		this.description = description;
		this.active = true;
	}

	public String getLeagueCode() {
		return leagueCode;
	}

	public void setLeagueCode(String leagueCode) {
		this.leagueCode = leagueCode;
	}

	public String getLeagueName() {
		return leagueName;
	}

	public void setLeagueName(String leagueName) {
		this.leagueName = leagueName;
	}

	public String getDescription() {
		return description;
	}

	public void setDescription(String description) {
		this.description = description;
	}

	public boolean isActive() {
		return active;
	}

	public void setActive(boolean active) {
		this.active = active;
	}
}
