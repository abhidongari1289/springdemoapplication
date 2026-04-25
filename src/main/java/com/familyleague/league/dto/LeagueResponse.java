package com.familyleague.league.dto;

import com.familyleague.league.entity.League;

public class LeagueResponse {

	private Long id;
	private String leagueCode;
	private String leagueName;
	private String description;
	private boolean active;

	public static LeagueResponse from(League league) {
		LeagueResponse r = new LeagueResponse();
		r.id = league.getId();
		r.leagueCode = league.getLeagueCode();
		r.leagueName = league.getLeagueName();
		r.description = league.getDescription();
		r.active = league.isActive();
		return r;
	}

	public Long getId() { return id; }
	public String getLeagueCode() { return leagueCode; }
	public String getLeagueName() { return leagueName; }
	public String getDescription() { return description; }
	public boolean isActive() { return active; }
}
