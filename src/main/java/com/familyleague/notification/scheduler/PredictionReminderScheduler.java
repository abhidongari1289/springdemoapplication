package com.familyleague.notification.scheduler;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import com.familyleague.match.entity.LeagueMatch;
import com.familyleague.match.repository.LeagueMatchRepository;
import com.familyleague.notification.service.NotificationService;
import com.familyleague.prediction.repository.MatchPredictionRepository;
import com.familyleague.user.entity.AppUser;
import com.familyleague.user.repository.UserRepository;

/**
 * Scans for upcoming match prediction lock windows and sends reminders to users
 * who have not yet submitted a prediction.
 */
@Component
public class PredictionReminderScheduler {

	private static final Logger log = LoggerFactory.getLogger(PredictionReminderScheduler.class);

	private final LeagueMatchRepository matchRepository;
	private final MatchPredictionRepository matchPredictionRepository;
	private final UserRepository userRepository;
	private final NotificationService notificationService;

	/** How many minutes before lock to send the reminder (default: 60) */
	@Value("${app.notification.reminder-before-lock-minutes:60}")
	private int reminderBeforeLockMinutes;

	public PredictionReminderScheduler(LeagueMatchRepository matchRepository,
			MatchPredictionRepository matchPredictionRepository,
			UserRepository userRepository,
			NotificationService notificationService) {
		this.matchRepository = matchRepository;
		this.matchPredictionRepository = matchPredictionRepository;
		this.userRepository = userRepository;
		this.notificationService = notificationService;
	}

	/** Runs every 15 minutes */
	@Scheduled(fixedDelayString = "${app.notification.reminder-check-interval-ms:900000}")
	public void sendPredictionReminders() {
		Instant now = Instant.now();
		Instant cutoff = now.plus(reminderBeforeLockMinutes, ChronoUnit.MINUTES);

		List<LeagueMatch> upcoming = matchRepository.findMatchesLockingBetween(now, cutoff);
		if (upcoming.isEmpty()) {
			log.debug("No matches locking in the next {} minutes.", reminderBeforeLockMinutes);
			return;
		}

		List<AppUser> allUsers = userRepository.findAll();
		for (LeagueMatch match : upcoming) {
			String matchInfo = "Match #" + match.getMatchNumber() + " ("
					+ match.getTeamA().getTeamName() + " vs " + match.getTeamB().getTeamName() + ")";
			for (AppUser user : allUsers) {
				boolean hasPrediction = matchPredictionRepository.findByMatchAndUser(match, user).isPresent();
				if (!hasPrediction) {
					notificationService.queuePredictionReminder(user, match.getId(), matchInfo);
					log.debug("Queued prediction reminder for user {} for {}", user.getEmail(), matchInfo);
				}
			}
		}
		log.info("Prediction reminder check complete. Processed {} upcoming matches.", upcoming.size());
	}
}
