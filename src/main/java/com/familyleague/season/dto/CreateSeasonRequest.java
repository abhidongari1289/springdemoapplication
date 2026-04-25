package com.familyleague.season.dto;

import java.time.LocalDate;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public class CreateSeasonRequest {

	@NotNull(message = "League id is required.")
	private Long leagueId;

	@NotBlank(message = "Season code is required.")
	@Size(max = 100, message = "Season code must not exceed 100 characters.")
	private String seasonCode;

	@NotBlank(message = "Season name is required.")
	@Size(max = 150, message = "Season name must not exceed 150 characters.")
	private String seasonName;

	@NotNull(message = "Season year is required.")
	private Integer seasonYear;

	private LocalDate startDate;
	private LocalDate endDate;

	public Long getLeagueId() { return leagueId; }
	public void setLeagueId(Long leagueId) { this.leagueId = leagueId; }

	public String getSeasonCode() { return seasonCode; }
	public void setSeasonCode(String seasonCode) { this.seasonCode = seasonCode; }

	public String getSeasonName() { return seasonName; }
	public void setSeasonName(String seasonName) { this.seasonName = seasonName; }

	public Integer getSeasonYear() { return seasonYear; }
	public void setSeasonYear(Integer seasonYear) { this.seasonYear = seasonYear; }

	public LocalDate getStartDate() { return startDate; }
	public void setStartDate(LocalDate startDate) { this.startDate = startDate; }

	public LocalDate getEndDate() { return endDate; }
	public void setEndDate(LocalDate endDate) { this.endDate = endDate; }
}
