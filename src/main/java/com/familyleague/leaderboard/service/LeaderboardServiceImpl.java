package com.familyleague.leaderboard.service;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.familyleague.leaderboard.entity.Leaderboard;
import com.familyleague.leaderboard.entity.LeaderboardEntry;
import com.familyleague.leaderboard.repository.LeaderboardEntryRepository;
import com.familyleague.leaderboard.repository.LeaderboardRepository;
import com.familyleague.scoring.repository.ScoringEventRepository;
import com.familyleague.season.entity.Season;
import com.familyleague.user.entity.AppUser;
import com.familyleague.user.repository.UserRepository;

@Service
public class LeaderboardServiceImpl implements LeaderboardService {

	private static final Logger log = LoggerFactory.getLogger(LeaderboardServiceImpl.class);

	private final LeaderboardRepository leaderboardRepository;
	private final LeaderboardEntryRepository leaderboardEntryRepository;
	private final ScoringEventRepository scoringEventRepository;
	private final UserRepository userRepository;

	public LeaderboardServiceImpl(LeaderboardRepository leaderboardRepository,
			LeaderboardEntryRepository leaderboardEntryRepository,
			ScoringEventRepository scoringEventRepository,
			UserRepository userRepository) {
		this.leaderboardRepository = leaderboardRepository;
		this.leaderboardEntryRepository = leaderboardEntryRepository;
		this.scoringEventRepository = scoringEventRepository;
		this.userRepository = userRepository;
	}

	@Override
	@Async
	@Transactional
	public void recalculate(Season season) {
		log.info("Recalculating leaderboard for season {}", season.getId());

		List<Object[]> rows = scoringEventRepository.sumPointsByUserForSeason(season);
		Map<Long, Integer> pointsMap = rows.stream()
				.collect(Collectors.toMap(
						r -> (Long) r[0],
						r -> ((Number) r[1]).intValue()));

		// Sort by points descending for rank assignment
		List<Map.Entry<Long, Integer>> sorted = new ArrayList<>(pointsMap.entrySet());
		sorted.sort(Map.Entry.<Long, Integer>comparingByValue(Comparator.reverseOrder()));

		// Delete previous leaderboard for this season if exists
		leaderboardRepository.findTopBySeasonOrderByCalculatedAtDesc(season)
				.ifPresent(old -> {
					leaderboardEntryRepository.deleteByLeaderboard(old);
					leaderboardRepository.delete(old);
				});

		Leaderboard leaderboard = leaderboardRepository.save(new Leaderboard(season));

		int rank = 1;
		int prev = -1;
		int sameRankCount = 0;
		for (int i = 0; i < sorted.size(); i++) {
			Long userId = sorted.get(i).getKey();
			int points = sorted.get(i).getValue();
			if (points != prev) {
				rank = i + 1 - sameRankCount;
				sameRankCount = 0;
			} else {
				sameRankCount++;
			}
			AppUser user = userRepository.findById(userId).orElse(null);
			if (user != null) {
				leaderboardEntryRepository.save(new LeaderboardEntry(leaderboard, user, points, rank));
			}
			prev = points;
		}

		log.info("Leaderboard recalculation complete for season {}", season.getId());
	}
}
