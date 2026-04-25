package com.familyleague.match.service;

import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import com.familyleague.match.dto.CreateMatchRequest;
import com.familyleague.match.dto.MatchResponse;

public interface MatchService {

	MatchResponse create(CreateMatchRequest request);

	List<MatchResponse> createBulk(List<CreateMatchRequest> requests);

	List<MatchResponse> findBySeason(Long seasonId);

	Page<MatchResponse> findBySeason(Long seasonId, Pageable pageable);

	MatchResponse findById(Long id);
}
