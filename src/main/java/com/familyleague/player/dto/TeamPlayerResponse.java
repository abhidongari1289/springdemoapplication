package com.familyleague.player.dto;

import com.familyleague.player.entity.TeamPlayer;

public class TeamPlayerResponse {

	private Long id;
	private Long seasonId;
	private Long teamId;
	private Long playerId;
	private String playerCode;
	private String playerName;
	private String playingRole;
	private Integer jerseyNumber;

	public static TeamPlayerResponse from(TeamPlayer tp) {
		TeamPlayerResponse r = new TeamPlayerResponse();
		r.id = tp.getId();
		r.seasonId = tp.getSeason().getId();
		r.teamId = tp.getTeam().getId();
		r.playerId = tp.getPlayer().getId();
		r.playerCode = tp.getPlayer().getPlayerCode();
		r.playerName = tp.getPlayer().getPlayerName();
		r.playingRole = tp.getPlayer().getPlayingRole();
		r.jerseyNumber = tp.getJerseyNumber();
		return r;
	}

	public Long getId() { return id; }
	public Long getSeasonId() { return seasonId; }
	public Long getTeamId() { return teamId; }
	public Long getPlayerId() { return playerId; }
	public String getPlayerCode() { return playerCode; }
	public String getPlayerName() { return playerName; }
	public String getPlayingRole() { return playingRole; }
	public Integer getJerseyNumber() { return jerseyNumber; }
}
