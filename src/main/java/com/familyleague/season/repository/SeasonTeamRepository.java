package com.familyleague.season.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.familyleague.season.entity.Season;
import com.familyleague.season.entity.SeasonTeam;
import com.familyleague.team.entity.Team;

public interface SeasonTeamRepository extends JpaRepository<SeasonTeam, Long> {

	boolean existsBySeasonAndTeam(Season season, Team team);

	List<SeasonTeam> findBySeasonIdOrderBySeedNumberAsc(Long seasonId);
}
