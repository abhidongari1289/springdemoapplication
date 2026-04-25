package com.familyleague.season.entity;

import java.time.Instant;
import java.time.LocalDate;

import com.familyleague.common.audit.AuditableEntity;
import com.familyleague.league.entity.League;
import com.familyleague.lookup.entity.LookupValue;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;

@Entity
@Table(name = "season", uniqueConstraints = @UniqueConstraint(name = "uk_season_code", columnNames = "season_code"))
public class Season extends AuditableEntity {

	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "league_id", nullable = false)
	private League league;

	@Column(name = "season_code", nullable = false, length = 100)
	private String seasonCode;

	@Column(name = "season_name", nullable = false, length = 150)
	private String seasonName;

	@Column(name = "season_year", nullable = false)
	private Integer seasonYear;

	@Column(name = "start_date")
	private LocalDate startDate;

	@Column(name = "end_date")
	private LocalDate endDate;

	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "status_lookup_id")
	private LookupValue status;

	@Column(name = "ranking_prediction_lock_at")
	private Instant rankingPredictionLockAt;

	@Column(name = "closed_at")
	private Instant closedAt;

	public Season() {
	}

	public Season(League league, String seasonCode, String seasonName, Integer seasonYear) {
		this.league = league;
		this.seasonCode = seasonCode;
		this.seasonName = seasonName;
		this.seasonYear = seasonYear;
	}

	public League getLeague() {
		return league;
	}

	public void setLeague(League league) {
		this.league = league;
	}

	public String getSeasonCode() {
		return seasonCode;
	}

	public void setSeasonCode(String seasonCode) {
		this.seasonCode = seasonCode;
	}

	public String getSeasonName() {
		return seasonName;
	}

	public void setSeasonName(String seasonName) {
		this.seasonName = seasonName;
	}

	public Integer getSeasonYear() {
		return seasonYear;
	}

	public void setSeasonYear(Integer seasonYear) {
		this.seasonYear = seasonYear;
	}

	public LocalDate getStartDate() {
		return startDate;
	}

	public void setStartDate(LocalDate startDate) {
		this.startDate = startDate;
	}

	public LocalDate getEndDate() {
		return endDate;
	}

	public void setEndDate(LocalDate endDate) {
		this.endDate = endDate;
	}

	public LookupValue getStatus() {
		return status;
	}

	public void setStatus(LookupValue status) {
		this.status = status;
	}

	public Instant getRankingPredictionLockAt() {
		return rankingPredictionLockAt;
	}

	public void setRankingPredictionLockAt(Instant rankingPredictionLockAt) {
		this.rankingPredictionLockAt = rankingPredictionLockAt;
	}

	public Instant getClosedAt() {
		return closedAt;
	}

	public void setClosedAt(Instant closedAt) {
		this.closedAt = closedAt;
	}
}
