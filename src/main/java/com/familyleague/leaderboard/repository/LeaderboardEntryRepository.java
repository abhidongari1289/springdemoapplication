package com.familyleague.leaderboard.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;

import com.familyleague.leaderboard.entity.Leaderboard;
import com.familyleague.leaderboard.entity.LeaderboardEntry;

public interface LeaderboardEntryRepository extends JpaRepository<LeaderboardEntry, Long> {

	@Query("SELECT e FROM LeaderboardEntry e JOIN FETCH e.user WHERE e.leaderboard = :leaderboard ORDER BY e.rank ASC")
	List<LeaderboardEntry> findByLeaderboardOrderByRankAsc(Leaderboard leaderboard);

	@Modifying
	@Query(value = "DELETE FROM leaderboard_entry WHERE leaderboard_id = :#{#leaderboard.id}", nativeQuery = true)
	void deleteByLeaderboard(Leaderboard leaderboard);
}
