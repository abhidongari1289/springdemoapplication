package com.familyleague.team.service;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.familyleague.common.exception.DuplicateResourceException;
import com.familyleague.common.exception.ResourceNotFoundException;
import com.familyleague.season.entity.Season;
import com.familyleague.season.entity.SeasonTeam;
import com.familyleague.season.repository.SeasonRepository;
import com.familyleague.season.repository.SeasonTeamRepository;
import com.familyleague.team.dto.AddTeamToSeasonRequest;
import com.familyleague.team.dto.CreateTeamRequest;
import com.familyleague.team.dto.SeasonTeamResponse;
import com.familyleague.team.dto.TeamResponse;
import com.familyleague.team.entity.Team;
import com.familyleague.team.repository.TeamRepository;

@Service
public class TeamServiceImpl implements TeamService {

	private final TeamRepository teamRepository;
	private final SeasonRepository seasonRepository;
	private final SeasonTeamRepository seasonTeamRepository;

	public TeamServiceImpl(TeamRepository teamRepository, SeasonRepository seasonRepository,
			SeasonTeamRepository seasonTeamRepository) {
		this.teamRepository = teamRepository;
		this.seasonRepository = seasonRepository;
		this.seasonTeamRepository = seasonTeamRepository;
	}

	@Override
	@Transactional
	public TeamResponse create(CreateTeamRequest request) {
		if (teamRepository.findByTeamCode(request.getTeamCode().toUpperCase()).isPresent()) {
			throw new DuplicateResourceException("Team with code '" + request.getTeamCode() + "' already exists.");
		}
		Team team = new Team(request.getTeamCode().toUpperCase(), request.getTeamName(), request.getShortName());
		return TeamResponse.from(teamRepository.save(team));
	}

	@Override
	@Transactional(readOnly = true)
	public List<TeamResponse> findAll() {
		return teamRepository.findAll().stream()
				.map(TeamResponse::from)
				.toList();
	}

	@Override
	@Transactional
	public SeasonTeamResponse addToSeason(Long seasonId, AddTeamToSeasonRequest request) {
		Season season = seasonRepository.findById(seasonId)
				.orElseThrow(() -> new ResourceNotFoundException("Season", "id", seasonId));
		Team team = teamRepository.findById(request.getTeamId())
				.orElseThrow(() -> new ResourceNotFoundException("Team", "id", request.getTeamId()));

		if (seasonTeamRepository.existsBySeasonAndTeam(season, team)) {
			throw new DuplicateResourceException("Team '" + team.getTeamName() + "' is already in this season.");
		}

		SeasonTeam seasonTeam = new SeasonTeam(season, team, request.getSeedNumber());
		return SeasonTeamResponse.from(seasonTeamRepository.save(seasonTeam));
	}

	@Override
	@Transactional(readOnly = true)
	public List<SeasonTeamResponse> findSeasonTeams(Long seasonId) {
		if (!seasonRepository.existsById(seasonId)) {
			throw new ResourceNotFoundException("Season", "id", seasonId);
		}
		return seasonTeamRepository.findBySeasonIdOrderBySeedNumberAsc(seasonId).stream()
				.map(SeasonTeamResponse::from)
				.toList();
	}
}
