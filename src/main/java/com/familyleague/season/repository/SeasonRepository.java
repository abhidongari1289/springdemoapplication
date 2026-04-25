package com.familyleague.season.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import com.familyleague.season.entity.Season;

public interface SeasonRepository extends JpaRepository<Season, Long> {

	Optional<Season> findBySeasonCode(String seasonCode);

	List<Season> findByLeagueIdOrderBySeasonYearDesc(Long leagueId);

	List<Season> findAllByOrderBySeasonYearDesc();

	Page<Season> findAllByOrderBySeasonYearDesc(Pageable pageable);
}
