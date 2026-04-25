package com.familyleague.team.dto;

import com.familyleague.season.entity.SeasonTeam;

public class SeasonTeamResponse {

	private Long id;
	private Long seasonId;
	private Long teamId;
	private String teamCode;
	private String teamName;
	private Integer seedNumber;

	public static SeasonTeamResponse from(SeasonTeam st) {
		SeasonTeamResponse r = new SeasonTeamResponse();
		r.id = st.getId();
		r.seasonId = st.getSeason().getId();
		r.teamId = st.getTeam().getId();
		r.teamCode = st.getTeam().getTeamCode();
		r.teamName = st.getTeam().getTeamName();
		r.seedNumber = st.getSeedNumber();
		return r;
	}

	public Long getId() { return id; }
	public Long getSeasonId() { return seasonId; }
	public Long getTeamId() { return teamId; }
	public String getTeamCode() { return teamCode; }
	public String getTeamName() { return teamName; }
	public Integer getSeedNumber() { return seedNumber; }
}
