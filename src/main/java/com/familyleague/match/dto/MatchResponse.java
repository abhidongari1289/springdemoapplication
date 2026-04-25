package com.familyleague.match.dto;

import java.time.Instant;

import com.familyleague.match.entity.LeagueMatch;

public class MatchResponse {

	private Long id;
	private Long seasonId;
	private String seasonName;
	private Integer matchNumber;
	private Long teamAId;
	private String teamAName;
	private Long teamBId;
	private String teamBName;
	private String venue;
	private Instant startTime;
	private Instant predictionLockAt;
	private String status;

	public static MatchResponse from(LeagueMatch m) {
		MatchResponse r = new MatchResponse();
		r.id = m.getId();
		r.seasonId = m.getSeason().getId();
		r.seasonName = m.getSeason().getSeasonName();
		r.matchNumber = m.getMatchNumber();
		r.teamAId = m.getTeamA().getId();
		r.teamAName = m.getTeamA().getTeamName();
		r.teamBId = m.getTeamB().getId();
		r.teamBName = m.getTeamB().getTeamName();
		r.venue = m.getVenue();
		r.startTime = m.getStartTime();
		r.predictionLockAt = m.getPredictionLockAt();
		r.status = m.getStatus() != null ? m.getStatus().getLookupValue() : null;
		return r;
	}

	public Long getId() { return id; }
	public Long getSeasonId() { return seasonId; }
	public String getSeasonName() { return seasonName; }
	public Integer getMatchNumber() { return matchNumber; }
	public Long getTeamAId() { return teamAId; }
	public String getTeamAName() { return teamAName; }
	public Long getTeamBId() { return teamBId; }
	public String getTeamBName() { return teamBName; }
	public String getVenue() { return venue; }
	public Instant getStartTime() { return startTime; }
	public Instant getPredictionLockAt() { return predictionLockAt; }
	public String getStatus() { return status; }
}
