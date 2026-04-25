package com.familyleague.prediction.service;

import java.time.Instant;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.familyleague.common.exception.PredictionLockedException;
import com.familyleague.common.exception.ResourceNotFoundException;
import com.familyleague.common.exception.SeasonClosedException;
import com.familyleague.match.entity.LeagueMatch;
import com.familyleague.match.repository.LeagueMatchRepository;
import com.familyleague.player.entity.Player;
import com.familyleague.player.repository.PlayerRepository;
import com.familyleague.player.repository.TeamPlayerRepository;
import com.familyleague.prediction.dto.LeagueRankingPredictionResponse;
import com.familyleague.prediction.dto.MatchPredictionResponse;
import com.familyleague.prediction.dto.SubmitLeagueRankingPredictionRequest;
import com.familyleague.prediction.dto.SubmitLeagueRankingPredictionRequest.RankEntry;
import com.familyleague.prediction.dto.SubmitMatchPredictionRequest;
import com.familyleague.prediction.dto.SubmitMatchPredictionRequest.MatchPredictionItemRequest;
import com.familyleague.prediction.entity.LeagueRankingPrediction;
import com.familyleague.prediction.entity.LeagueRankingPredictionEntry;
import com.familyleague.prediction.entity.MatchPrediction;
import com.familyleague.prediction.entity.MatchPredictionItem;
import com.familyleague.prediction.entity.PredictionType;
import com.familyleague.prediction.repository.LeagueRankingPredictionEntryRepository;
import com.familyleague.prediction.repository.LeagueRankingPredictionRepository;
import com.familyleague.prediction.repository.MatchPredictionItemRepository;
import com.familyleague.prediction.repository.MatchPredictionRepository;
import com.familyleague.prediction.repository.PredictionTypeRepository;
import com.familyleague.season.entity.Season;
import com.familyleague.season.repository.SeasonRepository;
import com.familyleague.season.repository.SeasonTeamRepository;
import com.familyleague.team.entity.Team;
import com.familyleague.team.repository.TeamRepository;
import com.familyleague.user.entity.AppUser;
import com.familyleague.user.repository.UserRepository;

@Service
public class PredictionServiceImpl implements PredictionService {

	private final MatchPredictionRepository matchPredictionRepository;
	private final MatchPredictionItemRepository matchPredictionItemRepository;
	private final LeagueRankingPredictionRepository rankingPredictionRepository;
	private final LeagueRankingPredictionEntryRepository rankingEntryRepository;
	private final PredictionTypeRepository predictionTypeRepository;
	private final LeagueMatchRepository matchRepository;
	private final SeasonRepository seasonRepository;
	private final SeasonTeamRepository seasonTeamRepository;
	private final TeamRepository teamRepository;
	private final PlayerRepository playerRepository;
	private final TeamPlayerRepository teamPlayerRepository;
	private final UserRepository userRepository;

	public PredictionServiceImpl(MatchPredictionRepository matchPredictionRepository,
			MatchPredictionItemRepository matchPredictionItemRepository,
			LeagueRankingPredictionRepository rankingPredictionRepository,
			LeagueRankingPredictionEntryRepository rankingEntryRepository,
			PredictionTypeRepository predictionTypeRepository,
			LeagueMatchRepository matchRepository,
			SeasonRepository seasonRepository,
			SeasonTeamRepository seasonTeamRepository,
			TeamRepository teamRepository,
			PlayerRepository playerRepository,
			TeamPlayerRepository teamPlayerRepository,
			UserRepository userRepository) {
		this.matchPredictionRepository = matchPredictionRepository;
		this.matchPredictionItemRepository = matchPredictionItemRepository;
		this.rankingPredictionRepository = rankingPredictionRepository;
		this.rankingEntryRepository = rankingEntryRepository;
		this.predictionTypeRepository = predictionTypeRepository;
		this.matchRepository = matchRepository;
		this.seasonRepository = seasonRepository;
		this.seasonTeamRepository = seasonTeamRepository;
		this.teamRepository = teamRepository;
		this.playerRepository = playerRepository;
		this.teamPlayerRepository = teamPlayerRepository;
		this.userRepository = userRepository;
	}

	@Override
	@Transactional
	public MatchPredictionResponse submitMatchPrediction(Long matchId,
			SubmitMatchPredictionRequest request, String email) {
		LeagueMatch match = matchRepository.findById(matchId)
				.orElseThrow(() -> new ResourceNotFoundException("Match", "id", matchId));
		AppUser user = loadUser(email);

		// Season must not be closed
		if (match.getSeason().getStatus() != null
				&& "SEASON_CLOSED".equals(match.getSeason().getStatus().getLookupKey())) {
			throw new SeasonClosedException("Season is closed. Predictions are not accepted.");
		}

		// Match must not already be completed
		if (match.getStatus() != null && "MATCH_COMPLETED".equals(match.getStatus().getLookupKey())) {
			throw new PredictionLockedException("Match " + matchId + " is already completed.");
		}

		// Enforce lock — backend always checks, regardless of scheduler
		if (Instant.now().isAfter(match.getPredictionLockAt()) || Instant.now().equals(match.getPredictionLockAt())) {
			throw new PredictionLockedException(
					"Prediction window is closed for match " + matchId + ".");
		}

		// Validate no duplicate predictionTypeCodes in request
		Set<String> typeCodes = new HashSet<>();
		for (MatchPredictionItemRequest itemReq : request.getItems()) {
			if (!typeCodes.add(itemReq.getPredictionTypeCode())) {
				throw new IllegalArgumentException(
						"Duplicate predictionTypeCode '" + itemReq.getPredictionTypeCode() + "' in request.");
			}
		}

		// Collect match team IDs for validation
		Set<Long> matchTeamIds = Set.of(match.getTeamA().getId(), match.getTeamB().getId());

		MatchPrediction prediction = matchPredictionRepository
				.findByMatchAndUser(match, user)
				.orElseGet(() -> new MatchPrediction(match, user));

		prediction.setSubmittedAt(Instant.now());
		MatchPrediction saved = matchPredictionRepository.save(prediction);

		// Replace all items
		matchPredictionItemRepository.deleteByMatchPrediction(saved);

		List<MatchPredictionItem> items = new ArrayList<>();
		for (MatchPredictionItemRequest itemReq : request.getItems()) {
			PredictionType predType = predictionTypeRepository.findByCode(itemReq.getPredictionTypeCode())
					.orElseThrow(() -> new ResourceNotFoundException("PredictionType", "code",
							itemReq.getPredictionTypeCode()));

			// PredictionType scope must be MATCH
			if (!"MATCH".equals(predType.getScope())) {
				throw new IllegalArgumentException(
						"PredictionType '" + predType.getCode() + "' is not valid for match predictions.");
			}

			MatchPredictionItem item = new MatchPredictionItem();
			item.setMatchPrediction(saved);
			item.setPredictionType(predType);
			item.setPredictedValue(itemReq.getPredictedValue());

			if (itemReq.getPredictedTeamId() != null) {
				Team team = teamRepository.findById(itemReq.getPredictedTeamId())
						.orElseThrow(() -> new ResourceNotFoundException("Team", "id", itemReq.getPredictedTeamId()));
				// Team must be one of the match's teams
				if (!matchTeamIds.contains(team.getId())) {
					throw new IllegalArgumentException(
							"Team '" + team.getTeamName() + "' is not playing in this match.");
				}
				item.setPredictedTeam(team);
			}
			if (itemReq.getPredictedPlayerId() != null) {
				Player player = playerRepository.findById(itemReq.getPredictedPlayerId())
						.orElseThrow(() -> new ResourceNotFoundException("Player", "id",
								itemReq.getPredictedPlayerId()));
				// Player must be registered for one of the match's teams in this season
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
				item.setPredictedPlayer(player);
			}
			items.add(matchPredictionItemRepository.save(item));
		}

		return MatchPredictionResponse.from(saved, items);
	}

	@Override
	@Transactional(readOnly = true)
	public MatchPredictionResponse getMyMatchPrediction(Long matchId, String email) {
		LeagueMatch match = matchRepository.findById(matchId)
				.orElseThrow(() -> new ResourceNotFoundException("Match", "id", matchId));
		AppUser user = loadUser(email);

		MatchPrediction prediction = matchPredictionRepository.findByMatchAndUser(match, user)
				.orElseThrow(() -> new ResourceNotFoundException("Prediction not found for this match."));

		return MatchPredictionResponse.from(prediction,
				matchPredictionItemRepository.findByMatchPrediction(prediction));
	}

	@Override
	@Transactional(readOnly = true)
	public List<MatchPredictionResponse> getAllMatchPredictions(Long matchId, String email) {
		LeagueMatch match = matchRepository.findById(matchId)
				.orElseThrow(() -> new ResourceNotFoundException("Match", "id", matchId));

		// Others' predictions only visible after lock
		if (Instant.now().isBefore(match.getPredictionLockAt())) {
			throw new PredictionLockedException(
					"Other users' predictions are visible only after the prediction window closes.");
		}

		return matchPredictionRepository.findByMatch(match).stream()
				.map(p -> MatchPredictionResponse.from(p,
						matchPredictionItemRepository.findByMatchPrediction(p)))
				.toList();
	}

	@Override
	@Transactional
	public LeagueRankingPredictionResponse submitLeagueRankingPrediction(Long seasonId,
			SubmitLeagueRankingPredictionRequest request, String email) {
		Season season = seasonRepository.findById(seasonId)
				.orElseThrow(() -> new ResourceNotFoundException("Season", "id", seasonId));
		AppUser user = loadUser(email);

		if (season.getStatus() != null && "SEASON_CLOSED".equals(season.getStatus().getLookupKey())) {
			throw new SeasonClosedException("Season is closed and cannot accept predictions.");
		}

		// Enforce ranking lock
		if (season.getRankingPredictionLockAt() != null
				&& !Instant.now().isBefore(season.getRankingPredictionLockAt())) {
			throw new PredictionLockedException(
					"League ranking prediction window is closed for this season.");
		}

		// Validate: every season team must appear exactly once
		List<Long> seasonTeamIds = seasonTeamRepository.findBySeasonIdOrderBySeedNumberAsc(seasonId)
				.stream().map(st -> st.getTeam().getId()).toList();

		List<Long> submittedTeamIds = request.getEntries().stream()
				.map(RankEntry::getTeamId).toList();

		if (!new HashSet<>(submittedTeamIds).equals(new HashSet<>(seasonTeamIds))) {
			throw new IllegalArgumentException(
					"Ranking prediction must include every team in the season exactly once.");
		}

		Set<Integer> ranks = request.getEntries().stream()
				.map(RankEntry::getPredictedRank).collect(Collectors.toSet());
		if (ranks.size() != request.getEntries().size()) {
			throw new IllegalArgumentException("Duplicate ranks are not allowed.");
		}
		// Ranks must be exactly 1..N (contiguous)
		for (int i = 1; i <= seasonTeamIds.size(); i++) {
			if (!ranks.contains(i)) {
				throw new IllegalArgumentException(
						"Ranks must be contiguous from 1 to " + seasonTeamIds.size()
								+ ". Rank " + i + " is missing.");
			}
		}

		LeagueRankingPrediction prediction = rankingPredictionRepository
				.findBySeasonAndUser(season, user)
				.orElseGet(() -> new LeagueRankingPrediction(season, user));
		prediction.setSubmittedAt(Instant.now());
		LeagueRankingPrediction saved = rankingPredictionRepository.save(prediction);

		rankingEntryRepository.deleteByLeagueRankingPrediction(saved);

		List<LeagueRankingPredictionEntry> entries = new ArrayList<>();
		for (RankEntry re : request.getEntries()) {
			Team team = teamRepository.findById(re.getTeamId())
					.orElseThrow(() -> new ResourceNotFoundException("Team", "id", re.getTeamId()));
			entries.add(rankingEntryRepository.save(
					new LeagueRankingPredictionEntry(saved, team, re.getPredictedRank())));
		}

		return LeagueRankingPredictionResponse.from(saved, entries);
	}

	@Override
	@Transactional(readOnly = true)
	public LeagueRankingPredictionResponse getMyLeagueRankingPrediction(Long seasonId, String email) {
		Season season = seasonRepository.findById(seasonId)
				.orElseThrow(() -> new ResourceNotFoundException("Season", "id", seasonId));
		AppUser user = loadUser(email);

		LeagueRankingPrediction prediction = rankingPredictionRepository.findBySeasonAndUser(season, user)
				.orElseThrow(() -> new ResourceNotFoundException(
						"No league ranking prediction found for this season."));

		return LeagueRankingPredictionResponse.from(prediction,
				rankingEntryRepository.findByLeagueRankingPredictionOrderByPredictedRankAsc(prediction));
	}

	private AppUser loadUser(String email) {
		return userRepository.findByEmail(email)
				.orElseThrow(() -> new ResourceNotFoundException("User", "email", email));
	}
}
