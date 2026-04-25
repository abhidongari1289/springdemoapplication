package com.familyleague.player.dto;

import com.familyleague.player.entity.Player;

public class PlayerResponse {

	private Long id;
	private String playerCode;
	private String playerName;
	private String playingRole;
	private boolean active;

	public static PlayerResponse from(Player player) {
		PlayerResponse r = new PlayerResponse();
		r.id = player.getId();
		r.playerCode = player.getPlayerCode();
		r.playerName = player.getPlayerName();
		r.playingRole = player.getPlayingRole();
		r.active = player.isActive();
		return r;
	}

	public Long getId() { return id; }
	public String getPlayerCode() { return playerCode; }
	public String getPlayerName() { return playerName; }
	public String getPlayingRole() { return playingRole; }
	public boolean isActive() { return active; }
}
