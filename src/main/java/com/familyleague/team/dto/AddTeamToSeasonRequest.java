package com.familyleague.team.dto;

import jakarta.validation.constraints.NotNull;

public class AddTeamToSeasonRequest {

	@NotNull(message = "Team id is required.")
	private Long teamId;

	private Integer seedNumber;

	public Long getTeamId() { return teamId; }
	public void setTeamId(Long teamId) { this.teamId = teamId; }

	public Integer getSeedNumber() { return seedNumber; }
	public void setSeedNumber(Integer seedNumber) { this.seedNumber = seedNumber; }
}
