package com.familyleague.result.service;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.familyleague.common.exception.ResourceNotFoundException;
import com.familyleague.common.exception.SeasonClosedException;
import com.familyleague.leaderboard.service.LeaderboardService;
import com.familyleague.lookup.repository.LookupValueRepository;
import com.familyleague.match.entity.LeagueMatch;
import com.familyleague.match.repository.LeagueMatchRepository;
import com.familyleague.player.repository.PlayerRepository;
import com.familyleague.player.repository.TeamPlayerRepository;
import com.familyleague.prediction.entity.PredictionType;
import com.familyleague.prediction.repository.PredictionTypeRepository;
import com.familyleague.result.dto.PublishFinalStandingsRequest;
import com.familyleague.result.dto.PublishMatchResultRequest;
import com.familyleague.result.entity.MatchResult;
import com.familyleague.result.entity.MatchResultItem;
import com.familyleague.result.entity.SeasonFinalStanding;
import com.familyleague.result.repository.MatchResultItemRepository;
import com.familyleague.result.repository.MatchResultRepository;
import com.familyleague.result.repository.SeasonFinalStandingRepository;
import com.familyleague.scoring.service.ScoringService;
import com.familyleague.notification.service.NotificationService;
import com.familyleague.season.entity.Season;
import com.familyleague.season.repository.SeasonRepository;
import com.familyleague.season.repository.SeasonTeamRepository;
import com.familyleague.team.repository.TeamRepository;
import com.familyleague.user.entity.AppUser;
import com.familyleague.user.repository.UserRepository;

@Service
public class ResultServiceImpl implements ResultService {

	private final MatchResultRepository matchResultRepository;
	private final MatchResultItemRepository matchResultItemRepository;
	private final SeasonFinalStandingRepository finalStandingRepository;
	private final LeagueMatchRepository matchRepository;
	private final SeasonRepository seasonRepository;
	private final SeasonTeamRepository seasonTeamRepository;
	private final TeamRepository teamRepository;
	private final PlayerRepository playerRepository;
	private final TeamPlayerRepository teamPlayerRepository;
	private final PredictionTypeRepository predictionTypeRepository;
	private final LookupValueRepository lookupValueRepository;
	private final UserRepository userRepository;
	private final ScoringService scoringService;
	private final LeaderboardService leaderboardService;
	private final NotificationService notificationService;

	public ResultServiceImpl(MatchResultRepository matchResultRepository,
			MatchResultItemRepository matchResultItemRepository,
			SeasonFinalStandingRepository finalStandingRepository,
			LeagueMatchRepository matchRepository,
			SeasonRepository seasonRepository,
			SeasonTeamRepository seasonTeamRepository,
			TeamRepository teamRepository,
			PlayerRepository playerRepository,
			TeamPlayerRepository teamPlayerRepository,
			PredictionTypeRepository predictionTypeRepository,
			LookupValueRepository lookupValueRepository,
			UserRepository userRepository,
			ScoringService scoringService,
			LeaderboardService leaderboardService,
			NotificationService notificationService) {
		this.matchResultRepository = matchResultRepository;
		this.matchResultItemRepository = matchResultItemRepository;
		this.finalStandingRepository = finalStandingRepository;
		this.matchRepository = matchRepository;
		this.seasonRepository = seasonRepository;
		this.seasonTeamRepository = seasonTeamRepository;
		this.teamRepository = teamRepository;
		this.playerRepository = playerRepository;
		this.teamPlayerRepository = teamPlayerRepository;
		this.predictionTypeRepository = predictionTypeRepository;
		this.lookupValueRepository = lookupValueRepository;
		this.userRepository = userRepository;
		this.scoringService = scoringService;
		this.leaderboardService = leaderboardService;
		this.notificationService = notificationService;
	}

	@Override
	@Transactional
	public void publishMatchResult(Long matchId, PublishMatchResultRequest request, String adminEmail) {
		LeagueMatch match = matchRepository.findById(matchId)
				.orElseThrow(() -> new ResourceNotFoundException("Match", "id", matchId));

		if (match.getSeason().getStatus() != null
				&& "SEASON_CLOSED".equals(match.getSeason().getStatus().getLookupKey())) {
			throw new SeasonClosedException("Season is closed. Cannot publish results.");
		}

		AppUser admin = userRepository.findByEmail(adminEmail)
				.orElseThrow(() -> new ResourceNotFoundException("User", "email", adminEmail));

		// Validate: no duplicate predictionTypeCodes in request
		Set<String> typeCodes = new HashSet<>();
		for (var itemReq : request.getItems()) {
			if (!typeCodes.add(itemReq.getPredictionTypeCode())) {
				throw new IllegalArgumentException(
						"Duplicate predictionTypeCode '" + itemReq.getPredictionTypeCode() + "' in result.");
			}
		}

		Set<Long> matchTeamIds = Set.of(match.getTeamA().getId(), match.getTeamB().getId());

		// Create or replace result
		MatchResult result = matchResultRepository.findByMatch(match)
				.orElseGet(() -> new MatchResult(match, admin));
		result.setPublishedBy(admin);
		MatchResult saved = matchResultRepository.save(result);

		matchResultItemRepository.deleteByMatchResult(saved);

		List<MatchResultItem> items = new ArrayList<>();
		for (var itemReq : request.getItems()) {
			PredictionType predType = predictionTypeRepository.findByCode(itemReq.getPredictionTypeCode())
					.orElseThrow(() -> new ResourceNotFoundException("PredictionType", "code",
							itemReq.getPredictionTypeCode()));

			// Scope must be MATCH
			if (!"MATCH".equals(predType.getScope())) {
				throw new IllegalArgumentException(
						"PredictionType '" + predType.getCode() + "' is not valid for match results.");
			}

			MatchResultItem item = new MatchResultItem();
			item.setMatchResult(saved);
			item.setPredictionType(predType);
			item.setResultValue(itemReq.getResultValue());

			if (itemReq.getResultTeamId() != null) {
				var team = teamRepository.findById(itemReq.getResultTeamId())
						.orElseThrow(() -> new ResourceNotFoundException("Team", "id", itemReq.getResultTeamId()));
				// Must be one of the match's teams
				if (!matchTeamIds.contains(team.getId())) {
					throw new IllegalArgumentException(
							"Team '" + team.getTeamName() + "' is not playing in this match.");
				}
				item.setResultTeam(team);
			}
			if (itemReq.getResultPlayerId() != null) {
				var player = playerRepository.findById(itemReq.getResultPlayerId())
						.orElseThrow(() -> new ResourceNotFoundException("Player", "id",
								itemReq.getResultPlayerId()));
				// Player must be registered in one of the match's teams for this season
				Season season = match.getSeason();
				boolean playerInMatch = teamPlayerRepository.existsBySeasonAndTeamAndPlayer(
						season, match.getTeamA(), player)
						|| teamPlayerRepository.existsBySeasonAndTeamAndPlayer(
								season, match.getTeamB(), player);
				if (!playerInMatch) {
					throw new IllegalArgumentException(
							"Player '" + player.getPlayerName()
									+ "' is not registered for any team in this match.");
				}
				item.setResultPlayer(player);
			}
			items.add(matchResultItemRepository.save(item));
		}

		// Update match status to COMPLETED
		lookupValueRepository.findByLookupKey("MATCH_COMPLETED").ifPresent(match::setStatus);
		matchRepository.save(match);

		// Trigger async scoring (leaderboard recalc runs after scoring completes)
		scoringService.calculateMatchScores(saved);

		// Notify admin that result was published (queued, sent by scheduler)
		String matchInfo = "Match #" + match.getMatchNumber() + " ("
				+ match.getTeamA().getTeamName() + " vs " + match.getTeamB().getTeamName() + ")";
		userRepository.findAllActive().stream()
				.filter(u -> u.getRoles().stream().anyMatch(r -> "ADMIN".equals(r.getCode())))
				.forEach(adminUser -> notificationService.queueResultPublishedAlert(adminUser, match.getId(), matchInfo));
	}

	@Override
	@Transactional
	public void publishFinalStandings(Long seasonId, PublishFinalStandingsRequest request, String adminEmail) {
		Season season = seasonRepository.findById(seasonId)
				.orElseThrow(() -> new ResourceNotFoundException("Season", "id", seasonId));

		if (season.getStatus() != null && "SEASON_CLOSED".equals(season.getStatus().getLookupKey())) {
			throw new SeasonClosedException("Season is already closed.");
		}

		AppUser admin = userRepository.findByEmail(adminEmail)
				.orElseThrow(() -> new ResourceNotFoundException("User", "email", adminEmail));

		// Validate: all season teams included exactly once, ranks 1..N contiguous
		List<Long> seasonTeamIds = seasonTeamRepository.findBySeasonIdOrderBySeedNumberAsc(seasonId)
				.stream().map(st -> st.getTeam().getId()).toList();

		List<Long> submittedTeamIds = request.getStandings().stream()
				.map(PublishFinalStandingsRequest.StandingEntry::getTeamId).toList();

		if (!new HashSet<>(submittedTeamIds).equals(new HashSet<>(seasonTeamIds))) {
			throw new IllegalArgumentException(
					"Final standings must include every team in the season exactly once.");
		}

		Set<Integer> ranks = request.getStandings().stream()
				.map(PublishFinalStandingsRequest.StandingEntry::getFinalRank)
				.collect(Collectors.toSet());
		if (ranks.size() != request.getStandings().size()) {
			throw new IllegalArgumentException("Duplicate final ranks are not allowed.");
		}
		for (int i = 1; i <= seasonTeamIds.size(); i++) {
			if (!ranks.contains(i)) {
				throw new IllegalArgumentException(
						"Final ranks must be contiguous from 1 to " + seasonTeamIds.size()
								+ ". Rank " + i + " is missing.");
			}
		}

		finalStandingRepository.deleteBySeasonId(seasonId);

		for (var entry : request.getStandings()) {
			var team = teamRepository.findById(entry.getTeamId())
					.orElseThrow(() -> new ResourceNotFoundException("Team", "id", entry.getTeamId()));
			finalStandingRepository.save(new SeasonFinalStanding(season, team, entry.getFinalRank(), admin));
		}

		// Trigger async season ranking scoring then leaderboard
		scoringService.calculateSeasonRankingScores(season);
		leaderboardService.recalculate(season);
	}

	@Override
	@Transactional
	public void closeSeason(Long seasonId, String adminEmail) {
		Season season = seasonRepository.findById(seasonId)
				.orElseThrow(() -> new ResourceNotFoundException("Season", "id", seasonId));

		if (season.getStatus() != null && "SEASON_CLOSED".equals(season.getStatus().getLookupKey())) {
			throw new SeasonClosedException("Season is already closed.");
		}

		lookupValueRepository.findByLookupKey("SEASON_CLOSED").ifPresent(season::setStatus);
		seasonRepository.save(season);
	}
}
