package com.familyleague.prediction.entity;

import com.familyleague.common.audit.AuditableEntity;
import com.familyleague.team.entity.Team;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;

@Entity
@Table(name = "league_ranking_prediction_entry", uniqueConstraints = {
		@UniqueConstraint(name = "uk_lrpe_prediction_team",
				columnNames = { "league_ranking_prediction_id", "team_id" }),
		@UniqueConstraint(name = "uk_lrpe_prediction_rank",
				columnNames = { "league_ranking_prediction_id", "predicted_rank" }) })
public class LeagueRankingPredictionEntry extends AuditableEntity {

	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "league_ranking_prediction_id", nullable = false)
	private LeagueRankingPrediction leagueRankingPrediction;

	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "team_id", nullable = false)
	private Team team;

	@Column(name = "predicted_rank", nullable = false)
	private Integer predictedRank;

	public LeagueRankingPredictionEntry() {}

	public LeagueRankingPredictionEntry(LeagueRankingPrediction prediction, Team team, Integer predictedRank) {
		this.leagueRankingPrediction = prediction;
		this.team = team;
		this.predictedRank = predictedRank;
	}

	public LeagueRankingPrediction getLeagueRankingPrediction() { return leagueRankingPrediction; }
	public void setLeagueRankingPrediction(LeagueRankingPrediction p) { this.leagueRankingPrediction = p; }

	public Team getTeam() { return team; }
	public void setTeam(Team team) { this.team = team; }

	public Integer getPredictedRank() { return predictedRank; }
	public void setPredictedRank(Integer predictedRank) { this.predictedRank = predictedRank; }
}
