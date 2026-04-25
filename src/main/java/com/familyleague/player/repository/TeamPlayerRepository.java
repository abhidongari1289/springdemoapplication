package com.familyleague.player.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.familyleague.player.entity.Player;
import com.familyleague.player.entity.TeamPlayer;
import com.familyleague.season.entity.Season;
import com.familyleague.team.entity.Team;

public interface TeamPlayerRepository extends JpaRepository<TeamPlayer, Long> {

	boolean existsBySeasonAndTeamAndPlayer(Season season, Team team, Player player);

	List<TeamPlayer> findBySeasonIdAndTeamIdOrderByJerseyNumberAsc(Long seasonId, Long teamId);
}
