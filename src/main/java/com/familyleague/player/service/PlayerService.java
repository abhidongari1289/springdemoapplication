package com.familyleague.player.service;

import java.util.List;

import com.familyleague.player.dto.AddPlayerToTeamRequest;
import com.familyleague.player.dto.CreatePlayerRequest;
import com.familyleague.player.dto.PlayerResponse;
import com.familyleague.player.dto.TeamPlayerResponse;

public interface PlayerService {

	PlayerResponse create(CreatePlayerRequest request);

	List<PlayerResponse> createBulk(List<CreatePlayerRequest> requests);

	List<PlayerResponse> findAll();

	TeamPlayerResponse addToTeam(Long seasonId, Long teamId, AddPlayerToTeamRequest request);

	List<TeamPlayerResponse> addToTeamBulk(Long seasonId, Long teamId, List<AddPlayerToTeamRequest> requests);

	List<TeamPlayerResponse> findTeamPlayers(Long seasonId, Long teamId);
}
