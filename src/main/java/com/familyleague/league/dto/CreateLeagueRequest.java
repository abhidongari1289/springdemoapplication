package com.familyleague.league.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public class CreateLeagueRequest {

	@NotBlank(message = "League code is required.")
	@Size(max = 100, message = "League code must not exceed 100 characters.")
	private String leagueCode;

	@NotBlank(message = "League name is required.")
	@Size(max = 150, message = "League name must not exceed 150 characters.")
	private String leagueName;

	@Size(max = 500, message = "Description must not exceed 500 characters.")
	private String description;

	public String getLeagueCode() { return leagueCode; }
	public void setLeagueCode(String leagueCode) { this.leagueCode = leagueCode; }

	public String getLeagueName() { return leagueName; }
	public void setLeagueName(String leagueName) { this.leagueName = leagueName; }

	public String getDescription() { return description; }
	public void setDescription(String description) { this.description = description; }
}
