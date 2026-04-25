package com.familyleague.league.service;

import java.util.List;

import com.familyleague.league.dto.CreateLeagueRequest;
import com.familyleague.league.dto.LeagueResponse;

public interface LeagueService {

	LeagueResponse create(CreateLeagueRequest request);

	List<LeagueResponse> findAll();

	LeagueResponse findById(Long id);
}
