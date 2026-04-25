package com.familyleague.team.dto;

import com.familyleague.team.entity.Team;

public class TeamResponse {

	private Long id;
	private String teamCode;
	private String teamName;
	private String shortName;
	private boolean active;

	public static TeamResponse from(Team team) {
		TeamResponse r = new TeamResponse();
		r.id = team.getId();
		r.teamCode = team.getTeamCode();
		r.teamName = team.getTeamName();
		r.shortName = team.getShortName();
		r.active = team.isActive();
		return r;
	}

	public Long getId() { return id; }
	public String getTeamCode() { return teamCode; }
	public String getTeamName() { return teamName; }
	public String getShortName() { return shortName; }
	public boolean isActive() { return active; }
}
