package com.familyleague.league.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.familyleague.league.entity.League;

public interface LeagueRepository extends JpaRepository<League, Long> {

	Optional<League> findByLeagueCode(String leagueCode);
}
