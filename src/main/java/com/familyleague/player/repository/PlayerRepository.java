package com.familyleague.player.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.familyleague.player.entity.Player;

public interface PlayerRepository extends JpaRepository<Player, Long> {

	Optional<Player> findByPlayerCode(String playerCode);
}
