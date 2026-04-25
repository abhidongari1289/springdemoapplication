package com.familyleague.team.service;

import java.util.List;

import com.familyleague.team.dto.AddTeamToSeasonRequest;
import com.familyleague.team.dto.CreateTeamRequest;
import com.familyleague.team.dto.SeasonTeamResponse;
import com.familyleague.team.dto.TeamResponse;

public interface TeamService {

	TeamResponse create(CreateTeamRequest request);

	List<TeamResponse> findAll();

	SeasonTeamResponse addToSeason(Long seasonId, AddTeamToSeasonRequest request);

	List<SeasonTeamResponse> findSeasonTeams(Long seasonId);
}
