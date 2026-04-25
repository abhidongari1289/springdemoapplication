package com.familyleague.player.dto;

import jakarta.validation.constraints.NotNull;

public class AddPlayerToTeamRequest {

	@NotNull(message = "Player id is required.")
	private Long playerId;

	private Integer jerseyNumber;

	public Long getPlayerId() { return playerId; }
	public void setPlayerId(Long playerId) { this.playerId = playerId; }

	public Integer getJerseyNumber() { return jerseyNumber; }
	public void setJerseyNumber(Integer jerseyNumber) { this.jerseyNumber = jerseyNumber; }
}
