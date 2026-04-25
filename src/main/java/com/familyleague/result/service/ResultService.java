package com.familyleague.result.service;

import com.familyleague.result.dto.PublishFinalStandingsRequest;
import com.familyleague.result.dto.PublishMatchResultRequest;

public interface ResultService {

	void publishMatchResult(Long matchId, PublishMatchResultRequest request, String adminEmail);

	void publishFinalStandings(Long seasonId, PublishFinalStandingsRequest request, String adminEmail);

	void closeSeason(Long seasonId, String adminEmail);
}
