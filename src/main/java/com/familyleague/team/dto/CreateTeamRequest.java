package com.familyleague.team.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public class CreateTeamRequest {

	@NotBlank(message = "Team code is required.")
	@Size(max = 100, message = "Team code must not exceed 100 characters.")
	private String teamCode;

	@NotBlank(message = "Team name is required.")
	@Size(max = 150, message = "Team name must not exceed 150 characters.")
	private String teamName;

	@Size(max = 50, message = "Short name must not exceed 50 characters.")
	private String shortName;

	public String getTeamCode() { return teamCode; }
	public void setTeamCode(String teamCode) { this.teamCode = teamCode; }

	public String getTeamName() { return teamName; }
	public void setTeamName(String teamName) { this.teamName = teamName; }

	public String getShortName() { return shortName; }
	public void setShortName(String shortName) { this.shortName = shortName; }
}
