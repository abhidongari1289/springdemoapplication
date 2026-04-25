package com.familyleague.season.service;

import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;

import com.familyleague.common.exception.DuplicateResourceException;
import com.familyleague.common.exception.ResourceNotFoundException;
import com.familyleague.common.exception.SeasonClosedException;
import com.familyleague.league.entity.League;
import com.familyleague.league.repository.LeagueRepository;
import com.familyleague.lookup.repository.LookupValueRepository;
import com.familyleague.season.dto.CreateSeasonRequest;
import com.familyleague.season.dto.SeasonResponse;
import com.familyleague.season.entity.Season;
import com.familyleague.season.repository.SeasonRepository;

@Service
public class SeasonServiceImpl implements SeasonService {

	private final SeasonRepository seasonRepository;
	private final LeagueRepository leagueRepository;
	private final LookupValueRepository lookupValueRepository;

	public SeasonServiceImpl(SeasonRepository seasonRepository, LeagueRepository leagueRepository,
			LookupValueRepository lookupValueRepository) {
		this.seasonRepository = seasonRepository;
		this.leagueRepository = leagueRepository;
		this.lookupValueRepository = lookupValueRepository;
	}

	@Override
	@Transactional
	public SeasonResponse create(CreateSeasonRequest request) {
		League league = leagueRepository.findById(request.getLeagueId())
				.orElseThrow(() -> new ResourceNotFoundException("League", "id", request.getLeagueId()));

		if (seasonRepository.findBySeasonCode(request.getSeasonCode().toUpperCase()).isPresent()) {
			throw new DuplicateResourceException("Season with code '" + request.getSeasonCode() + "' already exists.");
		}

		Season season = new Season(league, request.getSeasonCode().toUpperCase(),
				request.getSeasonName(), request.getSeasonYear());
		season.setStartDate(request.getStartDate());
		season.setEndDate(request.getEndDate());

		lookupValueRepository.findByLookupKey("SEASON_ACTIVE")
				.ifPresent(season::setStatus);

		return SeasonResponse.from(seasonRepository.save(season));
	}

	@Override
	@Transactional(readOnly = true)
	public List<SeasonResponse> findAll() {
		return seasonRepository.findAllByOrderBySeasonYearDesc().stream()
				.map(SeasonResponse::from)
				.toList();
	}

	@Override
	@Transactional(readOnly = true)
	public Page<SeasonResponse> findAll(Pageable pageable) {
		return seasonRepository.findAllByOrderBySeasonYearDesc(pageable)
				.map(SeasonResponse::from);
	}

	@Override
	@Transactional(readOnly = true)
	public SeasonResponse findById(Long id) {
		return seasonRepository.findById(id)
				.map(SeasonResponse::from)
				.orElseThrow(() -> new ResourceNotFoundException("Season", "id", id));
	}

	@Override
	@Transactional
	public SeasonResponse closeSeason(Long id) {
		Season season = seasonRepository.findById(id)
				.orElseThrow(() -> new ResourceNotFoundException("Season", "id", id));

		if (season.getStatus() != null
				&& "SEASON_CLOSED".equals(season.getStatus().getLookupKey())) {
			throw new SeasonClosedException("Season is already closed.");
		}

		lookupValueRepository.findByLookupKey("SEASON_CLOSED")
				.ifPresent(season::setStatus);
		season.setClosedAt(Instant.now());

		return SeasonResponse.from(seasonRepository.save(season));
	}
}
