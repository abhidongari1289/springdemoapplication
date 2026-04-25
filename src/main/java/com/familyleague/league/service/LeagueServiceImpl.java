package com.familyleague.league.service;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.familyleague.common.exception.DuplicateResourceException;
import com.familyleague.common.exception.ResourceNotFoundException;
import com.familyleague.league.dto.CreateLeagueRequest;
import com.familyleague.league.dto.LeagueResponse;
import com.familyleague.league.entity.League;
import com.familyleague.league.repository.LeagueRepository;

@Service
public class LeagueServiceImpl implements LeagueService {

	private final LeagueRepository leagueRepository;

	public LeagueServiceImpl(LeagueRepository leagueRepository) {
		this.leagueRepository = leagueRepository;
	}

	@Override
	@Transactional
	public LeagueResponse create(CreateLeagueRequest request) {
		if (leagueRepository.findByLeagueCode(request.getLeagueCode().toUpperCase()).isPresent()) {
			throw new DuplicateResourceException("League with code '" + request.getLeagueCode() + "' already exists.");
		}
		League league = new League(
				request.getLeagueCode().toUpperCase(),
				request.getLeagueName(),
				request.getDescription());
		return LeagueResponse.from(leagueRepository.save(league));
	}

	@Override
	@Transactional(readOnly = true)
	public List<LeagueResponse> findAll() {
		return leagueRepository.findAll().stream()
				.map(LeagueResponse::from)
				.toList();
	}

	@Override
	@Transactional(readOnly = true)
	public LeagueResponse findById(Long id) {
		return leagueRepository.findById(id)
				.map(LeagueResponse::from)
				.orElseThrow(() -> new ResourceNotFoundException("League", "id", id));
	}
}
