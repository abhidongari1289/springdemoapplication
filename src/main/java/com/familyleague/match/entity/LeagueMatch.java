package com.familyleague.match.entity;

import java.time.Instant;

import com.familyleague.common.audit.AuditableEntity;
import com.familyleague.lookup.entity.LookupValue;
import com.familyleague.season.entity.Season;
import com.familyleague.team.entity.Team;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;

@Entity
@Table(name = "match", uniqueConstraints = @UniqueConstraint(name = "uk_match_season_number", columnNames = {
		"season_id", "match_number" }))
public class LeagueMatch extends AuditableEntity {

	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "season_id", nullable = false)
	private Season season;

	@Column(name = "match_number", nullable = false)
	private Integer matchNumber;

	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "team_a_id", nullable = false)
	private Team teamA;

	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "team_b_id", nullable = false)
	private Team teamB;

	@Column(name = "venue", length = 150)
	private String venue;

	@Column(name = "start_time", nullable = false)
	private Instant startTime;

	@Column(name = "prediction_lock_at", nullable = false)
	private Instant predictionLockAt;

	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "status_lookup_id")
	private LookupValue status;

	public LeagueMatch() {
	}

	public LeagueMatch(Season season, Integer matchNumber, Team teamA, Team teamB, String venue,
			Instant startTime, Instant predictionLockAt, LookupValue status) {
		this.season = season;
		this.matchNumber = matchNumber;
		this.teamA = teamA;
		this.teamB = teamB;
		this.venue = venue;
		this.startTime = startTime;
		this.predictionLockAt = predictionLockAt;
		this.status = status;
	}

	public Season getSeason() {
		return season;
	}

	public void setSeason(Season season) {
		this.season = season;
	}

	public Integer getMatchNumber() {
		return matchNumber;
	}

	public void setMatchNumber(Integer matchNumber) {
		this.matchNumber = matchNumber;
	}

	public Team getTeamA() {
		return teamA;
	}

	public void setTeamA(Team teamA) {
		this.teamA = teamA;
	}

	public Team getTeamB() {
		return teamB;
	}

	public void setTeamB(Team teamB) {
		this.teamB = teamB;
	}

	public String getVenue() {
		return venue;
	}

	public void setVenue(String venue) {
		this.venue = venue;
	}

	public Instant getStartTime() {
		return startTime;
	}

	public void setStartTime(Instant startTime) {
		this.startTime = startTime;
	}

	public Instant getPredictionLockAt() {
		return predictionLockAt;
	}

	public void setPredictionLockAt(Instant predictionLockAt) {
		this.predictionLockAt = predictionLockAt;
	}

	public LookupValue getStatus() {
		return status;
	}

	public void setStatus(LookupValue status) {
		this.status = status;
	}
}
