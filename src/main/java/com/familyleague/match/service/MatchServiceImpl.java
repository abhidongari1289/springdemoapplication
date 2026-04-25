package com.familyleague.match.service;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.familyleague.common.exception.DuplicateResourceException;
import com.familyleague.common.exception.ResourceNotFoundException;
import com.familyleague.common.exception.SeasonClosedException;
import com.familyleague.lookup.repository.LookupValueRepository;
import com.familyleague.match.dto.CreateMatchRequest;
import com.familyleague.match.dto.MatchResponse;
import com.familyleague.match.entity.LeagueMatch;
import com.familyleague.match.repository.LeagueMatchRepository;
import com.familyleague.prediction.repository.LockRuleRepository;
import com.familyleague.season.entity.Season;
import com.familyleague.season.repository.SeasonRepository;
import com.familyleague.season.repository.SeasonTeamRepository;
import com.familyleague.team.entity.Team;
import com.familyleague.team.repository.TeamRepository;

@Service
public class MatchServiceImpl implements MatchService {

	private final LeagueMatchRepository matchRepository;
	private final SeasonRepository seasonRepository;
	private final TeamRepository teamRepository;
	private final SeasonTeamRepository seasonTeamRepository;
	private final LockRuleRepository lockRuleRepository;
	private final LookupValueRepository lookupValueRepository;

	public MatchServiceImpl(LeagueMatchRepository matchRepository, SeasonRepository seasonRepository,
			TeamRepository teamRepository, SeasonTeamRepository seasonTeamRepository,
			LockRuleRepository lockRuleRepository,
			LookupValueRepository lookupValueRepository) {
		this.matchRepository = matchRepository;
		this.seasonRepository = seasonRepository;
		this.teamRepository = teamRepository;
		this.seasonTeamRepository = seasonTeamRepository;
		this.lockRuleRepository = lockRuleRepository;
		this.lookupValueRepository = lookupValueRepository;
	}

	@Override
	@Transactional
	public MatchResponse create(CreateMatchRequest request) {
		Season season = seasonRepository.findById(request.getSeasonId())
				.orElseThrow(() -> new ResourceNotFoundException("Season", "id", request.getSeasonId()));

		if (season.getStatus() != null && "SEASON_CLOSED".equals(season.getStatus().getLookupKey())) {
			throw new SeasonClosedException("Cannot add matches to a closed season.");
		}

		Team teamA = teamRepository.findById(request.getTeamAId())
				.orElseThrow(() -> new ResourceNotFoundException("Team", "id", request.getTeamAId()));
		Team teamB = teamRepository.findById(request.getTeamBId())
				.orElseThrow(() -> new ResourceNotFoundException("Team", "id", request.getTeamBId()));

		if (teamA.getId().equals(teamB.getId())) {
			throw new IllegalArgumentException("Team A and Team B cannot be the same team.");
		}

		if (!seasonTeamRepository.existsBySeasonAndTeam(season, teamA)) {
			throw new IllegalArgumentException(
					"Team '" + teamA.getTeamName() + "' is not registered in this season.");
		}
		if (!seasonTeamRepository.existsBySeasonAndTeam(season, teamB)) {
			throw new IllegalArgumentException(
					"Team '" + teamB.getTeamName() + "' is not registered in this season.");
		}

		if (request.getStartTime() != null && !request.getStartTime().isAfter(Instant.now())) {
			throw new IllegalArgumentException("Match start time must be in the future.");
		}

		if (matchRepository.existsBySeasonAndMatchNumber(season, request.getMatchNumber())) {
			throw new DuplicateResourceException(
					"Match number " + request.getMatchNumber() + " already exists in this season.");
		}

		// Auto-calculate prediction lock time from MATCH lock rule
		int lockMinutes = lockRuleRepository
				.findByPredictionScopeAndPredictionTypeIsNull("MATCH")
				.map(rule -> rule.getClosesBeforeMinutes())
				.orElse(60);

		Instant predictionLockAt = request.getStartTime().minus(lockMinutes, ChronoUnit.MINUTES);

		var status = lookupValueRepository.findByLookupKey("MATCH_SCHEDULED").orElse(null);

		LeagueMatch match = new LeagueMatch(season, request.getMatchNumber(), teamA, teamB,
				request.getVenue(), request.getStartTime(), predictionLockAt, status);

		LeagueMatch saved = matchRepository.save(match);

		// Recalculate season ranking prediction lock if this is now the earliest match
		matchRepository.findFirstBySeasonOrderByStartTimeAsc(season).ifPresent(earliest -> {
			int seasonLockMinutes = lockRuleRepository
					.findByPredictionScopeAndPredictionTypeIsNull("SEASON")
					.map(rule -> rule.getClosesBeforeMinutes())
					.orElse(240);
			Instant rankingLock = earliest.getStartTime().minus(seasonLockMinutes, ChronoUnit.MINUTES);
			season.setRankingPredictionLockAt(rankingLock);
			seasonRepository.save(season);
		});

		return MatchResponse.from(saved);
	}

	@Override
	@Transactional
	public List<MatchResponse> createBulk(List<CreateMatchRequest> requests) {
		return requests.stream()
				.map(this::create)
				.toList();
	}

	@Override
	@Transactional(readOnly = true)
	public List<MatchResponse> findBySeason(Long seasonId) {
		Season season = seasonRepository.findById(seasonId)
				.orElseThrow(() -> new ResourceNotFoundException("Season", "id", seasonId));
		return matchRepository.findBySeasonOrderByMatchNumberAsc(season).stream()
				.map(MatchResponse::from)
				.toList();
	}

	@Override
	@Transactional(readOnly = true)
	public Page<MatchResponse> findBySeason(Long seasonId, Pageable pageable) {
		Season season = seasonRepository.findById(seasonId)
				.orElseThrow(() -> new ResourceNotFoundException("Season", "id", seasonId));
		return matchRepository.findBySeasonOrderByMatchNumberAsc(season, pageable)
				.map(MatchResponse::from);
	}

	@Override
	@Transactional(readOnly = true)
	public MatchResponse findById(Long id) {
		return matchRepository.findById(id)
				.map(MatchResponse::from)
				.orElseThrow(() -> new ResourceNotFoundException("Match", "id", id));
	}
}
