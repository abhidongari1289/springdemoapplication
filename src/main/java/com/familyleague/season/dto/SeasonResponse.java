package com.familyleague.season.dto;

import java.time.Instant;
import java.time.LocalDate;

import com.familyleague.season.entity.Season;

public class SeasonResponse {

	private Long id;
	private Long leagueId;
	private String leagueName;
	private String seasonCode;
	private String seasonName;
	private Integer seasonYear;
	private LocalDate startDate;
	private LocalDate endDate;
	private String status;
	private Instant rankingPredictionLockAt;
	private Instant closedAt;

	public static SeasonResponse from(Season season) {
		SeasonResponse r = new SeasonResponse();
		r.id = season.getId();
		r.leagueId = season.getLeague().getId();
		r.leagueName = season.getLeague().getLeagueName();
		r.seasonCode = season.getSeasonCode();
		r.seasonName = season.getSeasonName();
		r.seasonYear = season.getSeasonYear();
		r.startDate = season.getStartDate();
		r.endDate = season.getEndDate();
		r.status = season.getStatus() != null ? season.getStatus().getLookupValue() : null;
		r.rankingPredictionLockAt = season.getRankingPredictionLockAt();
		r.closedAt = season.getClosedAt();
		return r;
	}

	public Long getId() { return id; }
	public Long getLeagueId() { return leagueId; }
	public String getLeagueName() { return leagueName; }
	public String getSeasonCode() { return seasonCode; }
	public String getSeasonName() { return seasonName; }
	public Integer getSeasonYear() { return seasonYear; }
	public LocalDate getStartDate() { return startDate; }
	public LocalDate getEndDate() { return endDate; }
	public String getStatus() { return status; }
	public Instant getRankingPredictionLockAt() { return rankingPredictionLockAt; }
	public Instant getClosedAt() { return closedAt; }
}
