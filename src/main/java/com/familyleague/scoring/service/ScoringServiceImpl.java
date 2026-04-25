package com.familyleague.scoring.service;

import java.time.Instant;
import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.familyleague.prediction.entity.LeagueRankingPrediction;
import com.familyleague.prediction.entity.LeagueRankingPredictionEntry;
import com.familyleague.prediction.entity.MatchPrediction;
import com.familyleague.prediction.entity.MatchPredictionItem;
import com.familyleague.prediction.repository.LeagueRankingPredictionEntryRepository;
import com.familyleague.prediction.repository.LeagueRankingPredictionRepository;
import com.familyleague.prediction.repository.MatchPredictionItemRepository;
import com.familyleague.prediction.repository.MatchPredictionRepository;
import com.familyleague.result.entity.MatchResult;
import com.familyleague.result.entity.MatchResultItem;
import com.familyleague.result.entity.SeasonFinalStanding;
import com.familyleague.result.repository.MatchResultItemRepository;
import com.familyleague.result.repository.SeasonFinalStandingRepository;
import com.familyleague.leaderboard.service.LeaderboardService;
import com.familyleague.scoring.entity.ScoringEvent;
import com.familyleague.scoring.repository.ScoringEventRepository;
import com.familyleague.season.entity.Season;

@Service
public class ScoringServiceImpl implements ScoringService {

	private static final Logger log = LoggerFactory.getLogger(ScoringServiceImpl.class);

	private final MatchPredictionRepository matchPredictionRepository;
	private final MatchPredictionItemRepository matchPredictionItemRepository;
	private final MatchResultItemRepository matchResultItemRepository;
	private final LeagueRankingPredictionRepository rankingPredictionRepository;
	private final LeagueRankingPredictionEntryRepository rankingEntryRepository;
	private final SeasonFinalStandingRepository finalStandingRepository;
	private final ScoringEventRepository scoringEventRepository;
	private final LeaderboardService leaderboardService;

	public ScoringServiceImpl(MatchPredictionRepository matchPredictionRepository,
			MatchPredictionItemRepository matchPredictionItemRepository,
			MatchResultItemRepository matchResultItemRepository,
			LeagueRankingPredictionRepository rankingPredictionRepository,
			LeagueRankingPredictionEntryRepository rankingEntryRepository,
			SeasonFinalStandingRepository finalStandingRepository,
			ScoringEventRepository scoringEventRepository,
			LeaderboardService leaderboardService) {
		this.matchPredictionRepository = matchPredictionRepository;
		this.matchPredictionItemRepository = matchPredictionItemRepository;
		this.matchResultItemRepository = matchResultItemRepository;
		this.rankingPredictionRepository = rankingPredictionRepository;
		this.rankingEntryRepository = rankingEntryRepository;
		this.finalStandingRepository = finalStandingRepository;
		this.scoringEventRepository = scoringEventRepository;
		this.leaderboardService = leaderboardService;
	}

	@Override
	@Async
	@Transactional
	public void calculateMatchScores(MatchResult matchResult) {
		Season season = matchResult.getMatch().getSeason();
		Long matchId = matchResult.getMatch().getId();
		log.info("Calculating match scores for match {} in season {}", matchId, season.getId());

		// Clear previous scoring events for this match
		scoringEventRepository.deleteBySeasonAndMatchId(season, matchId);

		List<MatchResultItem> resultItems = matchResultItemRepository.findByMatchResult(matchResult);
		List<MatchPrediction> predictions = matchPredictionRepository.findByMatch(matchResult.getMatch());

		for (MatchPrediction prediction : predictions) {
			List<MatchPredictionItem> predItems = matchPredictionItemRepository.findByMatchPrediction(prediction);
			for (MatchPredictionItem predItem : predItems) {
				resultItems.stream()
						.filter(ri -> ri.getPredictionType().getId().equals(predItem.getPredictionType().getId()))
						.findFirst()
						.ifPresent(resultItem -> {
							boolean correct = evaluate(predItem, resultItem);
							if (correct) {
								ScoringEvent event = new ScoringEvent();
								event.setSeason(season);
								event.setMatchId(matchId);
								event.setUser(prediction.getUser());
								event.setPredictionType(predItem.getPredictionType());
								event.setSourcePredictionId(prediction.getId());
								event.setPointsAwarded(1);
								event.setReason(predItem.getPredictionType().getCode() + " correct");
								event.setCalculatedAt(Instant.now());
								scoringEventRepository.save(event);
							}
						});
			}
		}
		log.info("Match scoring complete for match {}", matchId);
		leaderboardService.recalculate(matchResult.getMatch().getSeason());
	}

	@Override
	@Async
	@Transactional
	public void calculateSeasonRankingScores(Season season) {
		log.info("Calculating season ranking scores for season {}", season.getId());

		List<SeasonFinalStanding> standings = finalStandingRepository.findBySeasonOrderByFinalRankAsc(season);
		List<LeagueRankingPrediction> predictions = rankingPredictionRepository.findBySeason(season);

		for (LeagueRankingPrediction prediction : predictions) {
			List<LeagueRankingPredictionEntry> entries =
					rankingEntryRepository.findByLeagueRankingPredictionOrderByPredictedRankAsc(prediction);
			for (SeasonFinalStanding standing : standings) {
				entries.stream()
						.filter(e -> e.getTeam().getId().equals(standing.getTeam().getId())
								&& e.getPredictedRank().equals(standing.getFinalRank()))
						.findFirst()
						.ifPresent(match -> {
							ScoringEvent event = new ScoringEvent();
							event.setSeason(season);
							event.setUser(prediction.getUser());
							event.setPredictionType(null);
							event.setSourcePredictionId(prediction.getId());
							event.setPointsAwarded(1);
							event.setReason("LEAGUE_TEAM_RANK correct for " + standing.getTeam().getTeamCode()
									+ " at rank " + standing.getFinalRank());
							event.setCalculatedAt(Instant.now());
							scoringEventRepository.save(event);
						});
			}
		}
		log.info("Season ranking scoring complete for season {}", season.getId());
		leaderboardService.recalculate(season);
	}

	private boolean evaluate(MatchPredictionItem predItem, MatchResultItem resultItem) {
		String valueType = predItem.getPredictionType().getValueType();
		return switch (valueType) {
			case "TEAM", "TEAM_OR_TIE" -> predItem.getPredictedTeam() != null
					&& resultItem.getResultTeam() != null
					&& predItem.getPredictedTeam().getId().equals(resultItem.getResultTeam().getId())
					|| (predItem.getPredictedValue() != null
							&& predItem.getPredictedValue().equals(resultItem.getResultValue()));
			case "PLAYER" -> predItem.getPredictedPlayer() != null
					&& resultItem.getResultPlayer() != null
					&& predItem.getPredictedPlayer().getId().equals(resultItem.getResultPlayer().getId());
			default -> predItem.getPredictedValue() != null
					&& predItem.getPredictedValue().equals(resultItem.getResultValue());
		};
	}
}
