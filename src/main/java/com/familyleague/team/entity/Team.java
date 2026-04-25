package com.familyleague.team.entity;

import com.familyleague.common.audit.AuditableEntity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;

@Entity
@Table(name = "team", uniqueConstraints = @UniqueConstraint(name = "uk_team_code", columnNames = "team_code"))
public class Team extends AuditableEntity {

	@Column(name = "team_code", nullable = false, length = 100)
	private String teamCode;

	@Column(name = "team_name", nullable = false, length = 150)
	private String teamName;

	@Column(name = "short_name", length = 50)
	private String shortName;

	@Column(name = "logo_url", length = 500)
	private String logoUrl;

	@Column(name = "active", nullable = false)
	private boolean active = true;

	public Team() {
	}

	public Team(String teamCode, String teamName, String shortName) {
		this.teamCode = teamCode;
		this.teamName = teamName;
		this.shortName = shortName;
		this.active = true;
	}

	public String getTeamCode() {
		return teamCode;
	}

	public void setTeamCode(String teamCode) {
		this.teamCode = teamCode;
	}

	public String getTeamName() {
		return teamName;
	}

	public void setTeamName(String teamName) {
		this.teamName = teamName;
	}

	public String getShortName() {
		return shortName;
	}

	public void setShortName(String shortName) {
		this.shortName = shortName;
	}

	public String getLogoUrl() {
		return logoUrl;
	}

	public void setLogoUrl(String logoUrl) {
		this.logoUrl = logoUrl;
	}

	public boolean isActive() {
		return active;
	}

	public void setActive(boolean active) {
		this.active = active;
	}
}
