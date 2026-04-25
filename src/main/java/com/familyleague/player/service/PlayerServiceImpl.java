package com.familyleague.player.service;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.familyleague.common.exception.DuplicateResourceException;
import com.familyleague.common.exception.ResourceNotFoundException;
import com.familyleague.player.dto.AddPlayerToTeamRequest;
import com.familyleague.player.dto.CreatePlayerRequest;
import com.familyleague.player.dto.PlayerResponse;
import com.familyleague.player.dto.TeamPlayerResponse;
import com.familyleague.player.entity.Player;
import com.familyleague.player.entity.TeamPlayer;
import com.familyleague.player.repository.PlayerRepository;
import com.familyleague.player.repository.TeamPlayerRepository;
import com.familyleague.season.entity.Season;
import com.familyleague.season.repository.SeasonRepository;
import com.familyleague.season.repository.SeasonTeamRepository;
import com.familyleague.team.entity.Team;
import com.familyleague.team.repository.TeamRepository;

@Service
public class PlayerServiceImpl implements PlayerService {

	private final PlayerRepository playerRepository;
	private final TeamPlayerRepository teamPlayerRepository;
	private final SeasonRepository seasonRepository;
	private final SeasonTeamRepository seasonTeamRepository;
	private final TeamRepository teamRepository;

	public PlayerServiceImpl(PlayerRepository playerRepository, TeamPlayerRepository teamPlayerRepository,
			SeasonRepository seasonRepository, SeasonTeamRepository seasonTeamRepository,
			TeamRepository teamRepository) {
		this.playerRepository = playerRepository;
		this.teamPlayerRepository = teamPlayerRepository;
		this.seasonRepository = seasonRepository;
		this.seasonTeamRepository = seasonTeamRepository;
		this.teamRepository = teamRepository;
	}

	@Override
	@Transactional
	public PlayerResponse create(CreatePlayerRequest request) {
		if (playerRepository.findByPlayerCode(request.getPlayerCode().toUpperCase()).isPresent()) {
			throw new DuplicateResourceException("Player with code '" + request.getPlayerCode() + "' already exists.");
		}
		Player player = new Player(request.getPlayerCode().toUpperCase(), request.getPlayerName(),
				request.getPlayingRole());
		return PlayerResponse.from(playerRepository.save(player));
	}

	@Override
	@Transactional
	public List<PlayerResponse> createBulk(List<CreatePlayerRequest> requests) {
		return requests.stream()
				.map(this::create)
				.toList();
	}

	@Override
	@Transactional(readOnly = true)
	public List<PlayerResponse> findAll() {
		return playerRepository.findAll().stream()
				.map(PlayerResponse::from)
				.toList();
	}

	@Override
	@Transactional
	public TeamPlayerResponse addToTeam(Long seasonId, Long teamId, AddPlayerToTeamRequest request) {
		Season season = seasonRepository.findById(seasonId)
				.orElseThrow(() -> new ResourceNotFoundException("Season", "id", seasonId));
		Team team = teamRepository.findById(teamId)
				.orElseThrow(() -> new ResourceNotFoundException("Team", "id", teamId));
		Player player = playerRepository.findById(request.getPlayerId())
				.orElseThrow(() -> new ResourceNotFoundException("Player", "id", request.getPlayerId()));

		if (!seasonTeamRepository.existsBySeasonAndTeam(season, team)) {
			throw new IllegalArgumentException(
					"Team '" + team.getTeamName() + "' is not registered in season '" + season.getSeasonName() + "'.");
		}
		if (teamPlayerRepository.existsBySeasonAndTeamAndPlayer(season, team, player)) {
			throw new DuplicateResourceException(
					"Player '" + player.getPlayerName() + "' is already in this team for this season.");
		}

		TeamPlayer tp = new TeamPlayer(season, team, player, request.getJerseyNumber());
		return TeamPlayerResponse.from(teamPlayerRepository.save(tp));
	}

	@Override
	@Transactional
	public List<TeamPlayerResponse> addToTeamBulk(Long seasonId, Long teamId, List<AddPlayerToTeamRequest> requests) {
		return requests.stream()
				.map(r -> addToTeam(seasonId, teamId, r))
				.toList();
	}

	@Override
	@Transactional(readOnly = true)
	public List<TeamPlayerResponse> findTeamPlayers(Long seasonId, Long teamId) {
		return teamPlayerRepository.findBySeasonIdAndTeamIdOrderByJerseyNumberAsc(seasonId, teamId).stream()
				.map(TeamPlayerResponse::from)
				.toList();
	}
}
