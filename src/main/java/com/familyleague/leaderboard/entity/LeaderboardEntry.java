package com.familyleague.leaderboard.entity;

import com.familyleague.common.audit.AuditableEntity;
import com.familyleague.user.entity.AppUser;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;

@Entity
@Table(name = "leaderboard_entry", uniqueConstraints = @UniqueConstraint(
		name = "uk_leaderboard_entry_board_user", columnNames = { "leaderboard_id", "user_id" }))
public class LeaderboardEntry extends AuditableEntity {

	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "leaderboard_id", nullable = false)
	private Leaderboard leaderboard;

	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "user_id", nullable = false)
	private AppUser user;

	@Column(name = "total_points", nullable = false)
	private Integer totalPoints;

	@Column(name = "rank", nullable = false)
	private Integer rank;

	public LeaderboardEntry() {}

	public LeaderboardEntry(Leaderboard leaderboard, AppUser user, Integer totalPoints, Integer rank) {
		this.leaderboard = leaderboard;
		this.user = user;
		this.totalPoints = totalPoints;
		this.rank = rank;
	}

	public Leaderboard getLeaderboard() { return leaderboard; }
	public void setLeaderboard(Leaderboard leaderboard) { this.leaderboard = leaderboard; }

	public AppUser getUser() { return user; }
	public void setUser(AppUser user) { this.user = user; }

	public Integer getTotalPoints() { return totalPoints; }
	public void setTotalPoints(Integer totalPoints) { this.totalPoints = totalPoints; }

	public Integer getRank() { return rank; }
	public void setRank(Integer rank) { this.rank = rank; }
}
