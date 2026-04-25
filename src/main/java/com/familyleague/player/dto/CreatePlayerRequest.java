package com.familyleague.player.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public class CreatePlayerRequest {

	@NotBlank(message = "Player code is required.")
	@Size(max = 100, message = "Player code must not exceed 100 characters.")
	private String playerCode;

	@NotBlank(message = "Player name is required.")
	@Size(max = 150, message = "Player name must not exceed 150 characters.")
	private String playerName;

	@Size(max = 100, message = "Playing role must not exceed 100 characters.")
	private String playingRole;

	public String getPlayerCode() { return playerCode; }
	public void setPlayerCode(String playerCode) { this.playerCode = playerCode; }

	public String getPlayerName() { return playerName; }
	public void setPlayerName(String playerName) { this.playerName = playerName; }

	public String getPlayingRole() { return playingRole; }
	public void setPlayingRole(String playingRole) { this.playingRole = playingRole; }
}
