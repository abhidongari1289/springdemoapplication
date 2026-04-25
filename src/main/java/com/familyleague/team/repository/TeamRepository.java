package com.familyleague.team.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.familyleague.team.entity.Team;

public interface TeamRepository extends JpaRepository<Team, Long> {

	Optional<Team> findByTeamCode(String teamCode);
}
