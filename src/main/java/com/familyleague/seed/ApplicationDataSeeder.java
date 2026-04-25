package com.familyleague.seed;

import java.time.Duration;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.util.List;

import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import com.familyleague.league.entity.League;
import com.familyleague.league.repository.LeagueRepository;
import com.familyleague.lookup.entity.LookupType;
import com.familyleague.lookup.entity.LookupValue;
import com.familyleague.lookup.repository.LookupTypeRepository;
import com.familyleague.lookup.repository.LookupValueRepository;
import com.familyleague.match.entity.LeagueMatch;
import com.familyleague.match.repository.LeagueMatchRepository;
import com.familyleague.notification.entity.EmailTemplate;
import com.familyleague.notification.entity.NotificationEventType;
import com.familyleague.notification.repository.EmailTemplateRepository;
import com.familyleague.notification.repository.NotificationEventTypeRepository;
import com.familyleague.player.entity.Player;
import com.familyleague.player.entity.TeamPlayer;
import com.familyleague.player.repository.PlayerRepository;
import com.familyleague.player.repository.TeamPlayerRepository;
import com.familyleague.prediction.entity.LockRule;
import com.familyleague.prediction.entity.PredictionType;
import com.familyleague.prediction.entity.ScoringRule;
import com.familyleague.prediction.repository.LockRuleRepository;
import com.familyleague.prediction.repository.PredictionTypeRepository;
import com.familyleague.prediction.repository.ScoringRuleRepository;
import com.familyleague.season.entity.Season;
import com.familyleague.season.entity.SeasonTeam;
import com.familyleague.season.repository.SeasonRepository;
import com.familyleague.season.repository.SeasonTeamRepository;
import com.familyleague.security.entity.Role;
import com.familyleague.security.repository.RoleRepository;
import com.familyleague.team.entity.Team;
import com.familyleague.team.repository.TeamRepository;
import org.springframework.security.crypto.password.PasswordEncoder;

import com.familyleague.user.entity.AppUser;
import com.familyleague.user.repository.UserRepository;

@Component
public class ApplicationDataSeeder implements ApplicationRunner {

	private static final ZoneId INDIA_ZONE = ZoneId.of("Asia/Kolkata");
	// Demo password: admin1234 / user1234 — for local/dev only
	private static final String DEMO_ADMIN_PASSWORD = "admin1234";
	private static final String DEMO_USER_PASSWORD = "user1234";

	private final PasswordEncoder passwordEncoder;
	private final RoleRepository roleRepository;
	private final UserRepository userRepository;
	private final LookupTypeRepository lookupTypeRepository;
	private final LookupValueRepository lookupValueRepository;
	private final PredictionTypeRepository predictionTypeRepository;
	private final ScoringRuleRepository scoringRuleRepository;
	private final LockRuleRepository lockRuleRepository;
	private final NotificationEventTypeRepository notificationEventTypeRepository;
	private final EmailTemplateRepository emailTemplateRepository;
	private final LeagueRepository leagueRepository;
	private final SeasonRepository seasonRepository;
	private final TeamRepository teamRepository;
	private final SeasonTeamRepository seasonTeamRepository;
	private final PlayerRepository playerRepository;
	private final TeamPlayerRepository teamPlayerRepository;
	private final LeagueMatchRepository leagueMatchRepository;

	public ApplicationDataSeeder(PasswordEncoder passwordEncoder,
			RoleRepository roleRepository, UserRepository userRepository,
			LookupTypeRepository lookupTypeRepository, LookupValueRepository lookupValueRepository,
			PredictionTypeRepository predictionTypeRepository, ScoringRuleRepository scoringRuleRepository,
			LockRuleRepository lockRuleRepository, NotificationEventTypeRepository notificationEventTypeRepository,
			EmailTemplateRepository emailTemplateRepository, LeagueRepository leagueRepository,
			SeasonRepository seasonRepository, TeamRepository teamRepository,
			SeasonTeamRepository seasonTeamRepository, PlayerRepository playerRepository,
			TeamPlayerRepository teamPlayerRepository, LeagueMatchRepository leagueMatchRepository) {
		this.passwordEncoder = passwordEncoder;
		this.roleRepository = roleRepository;
		this.userRepository = userRepository;
		this.lookupTypeRepository = lookupTypeRepository;
		this.lookupValueRepository = lookupValueRepository;
		this.predictionTypeRepository = predictionTypeRepository;
		this.scoringRuleRepository = scoringRuleRepository;
		this.lockRuleRepository = lockRuleRepository;
		this.notificationEventTypeRepository = notificationEventTypeRepository;
		this.emailTemplateRepository = emailTemplateRepository;
		this.leagueRepository = leagueRepository;
		this.seasonRepository = seasonRepository;
		this.teamRepository = teamRepository;
		this.seasonTeamRepository = seasonTeamRepository;
		this.playerRepository = playerRepository;
		this.teamPlayerRepository = teamPlayerRepository;
		this.leagueMatchRepository = leagueMatchRepository;
	}

	@Override
	@Transactional
	public void run(ApplicationArguments args) {
		SeedContext context = seedMasterData();
		seedDemoData(context);
	}

	private SeedContext seedMasterData() {
		Role adminRole = role("ADMIN", "Administrator", "Can manage league setup, results, and notifications");
		Role userRole = role("USER", "User", "Can submit predictions and view leaderboards");

		LookupType matchStatus = lookupType("MATCH_STATUS", "Match Status", "Lifecycle status for matches");
		LookupValue matchScheduled = lookupValue("MATCH_SCHEDULED", matchStatus, "SCHEDULED", "Scheduled",
				"Match is scheduled", 1);
		lookupValue("MATCH_LOCKED", matchStatus, "LOCKED", "Locked", "Prediction window is closed", 2);
		lookupValue("MATCH_COMPLETED", matchStatus, "COMPLETED", "Completed", "Match result is published", 3);

		LookupType seasonStatus = lookupType("SEASON_STATUS", "Season Status", "Lifecycle status for seasons");
		LookupValue seasonActive = lookupValue("SEASON_ACTIVE", seasonStatus, "ACTIVE", "Active",
				"Season is active", 1);
		lookupValue("SEASON_CLOSED", seasonStatus, "CLOSED", "Closed", "Season cannot be amended", 2);

		LookupType emailStatus = lookupType("EMAIL_STATUS", "Email Status", "Status for email attempts");
		lookupValue("EMAIL_PENDING", emailStatus, "PENDING", "Pending", "Email is waiting to be sent", 1);
		lookupValue("EMAIL_SENT", emailStatus, "SENT", "Sent", "Email sent successfully", 2);
		lookupValue("EMAIL_FAILED", emailStatus, "FAILED", "Failed", "Email sending failed", 3);

		PredictionType matchWinner = predictionType("MATCH_WINNER", "Match Winner", "MATCH", "TEAM_OR_TIE");
		PredictionType tossWinner = predictionType("TOSS_WINNER", "Toss Winner", "MATCH", "TEAM");
		PredictionType playerOfMatch = predictionType("PLAYER_OF_MATCH", "Player Of The Match", "MATCH", "PLAYER");
		PredictionType leagueTeamRank = predictionType("LEAGUE_TEAM_RANK", "League Team Rank", "SEASON", "RANK");

		scoringRule(matchWinner, "EXACT_TEAM_OR_TIE_MATCH", 1);
		scoringRule(tossWinner, "EXACT_TEAM_MATCH", 1);
		scoringRule(playerOfMatch, "EXACT_PLAYER_MATCH", 1);
		scoringRule(leagueTeamRank, "EXACT_RANK_MATCH", 1);

		lockRule("MATCH", 60);
		lockRule("SEASON", 240);

		NotificationEventType predictionReminder = notificationEventType("MATCH_PREDICTION_REMINDER",
				"Match Prediction Reminder", "Reminder for users who have not submitted a match prediction");
		NotificationEventType resultPublished = notificationEventType("RESULT_PUBLISHED_ADMIN_ALERT",
				"Result Published Admin Alert", "Alert sent to admin after result publishing");
		NotificationEventType leaderboardRecalculated = notificationEventType("LEADERBOARD_RECALCULATED",
				"Leaderboard Recalculated", "Notification after async leaderboard recalculation");
		NotificationEventType bulkMessage = notificationEventType("BULK_ADMIN_MESSAGE", "Bulk Admin Message",
				"Custom bulk communication from admin");

		emailTemplate("MATCH_PREDICTION_REMINDER_DEFAULT", predictionReminder, "Prediction closing soon",
				"Your prediction window for {{matchName}} closes at {{lockTime}}.");
		emailTemplate("RESULT_PUBLISHED_ADMIN_ALERT_DEFAULT", resultPublished, "Result published",
				"Result for {{matchName}} has been published and scoring is queued.");
		emailTemplate("LEADERBOARD_RECALCULATED_DEFAULT", leaderboardRecalculated, "Leaderboard updated",
				"Leaderboard for {{seasonName}} has been recalculated.");
		emailTemplate("BULK_ADMIN_MESSAGE_DEFAULT", bulkMessage, "{{subject}}", "{{message}}");

		return new SeedContext(adminRole, userRole, seasonActive, matchScheduled);
	}

	private void seedDemoData(SeedContext context) {
		seedDemoUsers(context);

		League league = league("FPL", "Family Premier League",
				"Demo league seeded for local Family League development");

		ZonedDateTime firstMatchTime = ZonedDateTime.of(2026, 5, 1, 18, 0, 0, 0, INDIA_ZONE);
		Season season = season(league, "FPL_2026", "Family Premier League 2026", 2026,
				LocalDate.of(2026, 5, 1), LocalDate.of(2026, 5, 15), context.seasonActive(),
				firstMatchTime.minusMinutes(240));

		Team alpha = team("TEAM_ALPHA", "Team Alpha", "ALP");
		Team bravo = team("TEAM_BRAVO", "Team Bravo", "BRV");
		Team charlie = team("TEAM_CHARLIE", "Team Charlie", "CHA");
		Team delta = team("TEAM_DELTA", "Team Delta", "DEL");

		linkSeasonTeam(season, alpha, 1);
		linkSeasonTeam(season, bravo, 2);
		linkSeasonTeam(season, charlie, 3);
		linkSeasonTeam(season, delta, 4);

		seedTeamPlayers(season, alpha, "ALPHA", List.of("Aarav Alpha", "Anaya Alpha", "Arjun Alpha"));
		seedTeamPlayers(season, bravo, "BRAVO", List.of("Bhavya Bravo", "Bina Bravo", "Bharat Bravo"));
		seedTeamPlayers(season, charlie, "CHARLIE", List.of("Charan Charlie", "Chitra Charlie", "Chetan Charlie"));
		seedTeamPlayers(season, delta, "DELTA", List.of("Dev Delta", "Diya Delta", "Daksh Delta"));

		match(season, 1, alpha, bravo, "Family Ground 1", firstMatchTime, context.matchScheduled());
		match(season, 2, charlie, delta, "Family Ground 2", firstMatchTime.plusDays(1), context.matchScheduled());
		match(season, 3, alpha, charlie, "Family Ground 1", firstMatchTime.plusDays(2), context.matchScheduled());
	}

	private void seedDemoUsers(SeedContext context) {
		AppUser admin = user("admin@familyleague.local", DEMO_ADMIN_PASSWORD, "Family League Admin", "Admin Avatar");
		admin.getRoles().add(context.adminRole());
		userRepository.save(admin);

		AppUser user = user("user@familyleague.local", DEMO_USER_PASSWORD, "Family League User", "User Avatar");
		user.getRoles().add(context.userRole());
		userRepository.save(user);
	}

	private Role role(String code, String name, String description) {
		return roleRepository.findByCode(code)
				.orElseGet(() -> roleRepository.save(new Role(code, name, description)));
	}

	private AppUser user(String email, String rawPassword, String displayName, String avatarName) {
		return userRepository.findByEmail(email)
				.orElseGet(() -> userRepository.save(
						new AppUser(email, passwordEncoder.encode(rawPassword), displayName, avatarName)));
	}

	private LookupType lookupType(String typeCode, String typeName, String description) {
		return lookupTypeRepository.findByTypeCode(typeCode)
				.orElseGet(() -> lookupTypeRepository.save(new LookupType(typeCode, typeName, description)));
	}

	private LookupValue lookupValue(String lookupKey, LookupType lookupType, String lookupValue, String displayName,
			String description, Integer sortOrder) {
		return lookupValueRepository.findByLookupKey(lookupKey)
				.orElseGet(() -> lookupValueRepository.save(
						new LookupValue(lookupKey, lookupType, lookupValue, displayName, description, sortOrder)));
	}

	private PredictionType predictionType(String code, String name, String scope, String valueType) {
		return predictionTypeRepository.findByCode(code)
				.orElseGet(() -> predictionTypeRepository.save(new PredictionType(code, name, scope, valueType)));
	}

	private void scoringRule(PredictionType predictionType, String evaluatorCode, Integer points) {
		if (!scoringRuleRepository.existsByPredictionTypeAndEvaluatorCode(predictionType, evaluatorCode)) {
			scoringRuleRepository.save(new ScoringRule(predictionType, evaluatorCode, points));
		}
	}

	private void lockRule(String predictionScope, Integer closesBeforeMinutes) {
		lockRuleRepository.findByPredictionScopeAndPredictionTypeIsNull(predictionScope)
				.orElseGet(() -> lockRuleRepository.save(new LockRule(predictionScope, null, closesBeforeMinutes)));
	}

	private NotificationEventType notificationEventType(String code, String name, String description) {
		return notificationEventTypeRepository.findByCode(code)
				.orElseGet(() -> notificationEventTypeRepository.save(new NotificationEventType(code, name, description)));
	}

	private void emailTemplate(String templateCode, NotificationEventType eventType, String subject, String body) {
		emailTemplateRepository.findByTemplateCode(templateCode)
				.orElseGet(() -> emailTemplateRepository.save(new EmailTemplate(templateCode, eventType, subject, body)));
	}

	private League league(String leagueCode, String leagueName, String description) {
		return leagueRepository.findByLeagueCode(leagueCode)
				.orElseGet(() -> leagueRepository.save(new League(leagueCode, leagueName, description)));
	}

	private Season season(League league, String seasonCode, String seasonName, Integer seasonYear,
			LocalDate startDate, LocalDate endDate, LookupValue status, ZonedDateTime rankingLockAt) {
		return seasonRepository.findBySeasonCode(seasonCode)
				.orElseGet(() -> {
					Season season = new Season(league, seasonCode, seasonName, seasonYear);
					season.setStartDate(startDate);
					season.setEndDate(endDate);
					season.setStatus(status);
					season.setRankingPredictionLockAt(rankingLockAt.toInstant());
					return seasonRepository.save(season);
				});
	}

	private Team team(String teamCode, String teamName, String shortName) {
		return teamRepository.findByTeamCode(teamCode)
				.orElseGet(() -> teamRepository.save(new Team(teamCode, teamName, shortName)));
	}

	private void linkSeasonTeam(Season season, Team team, Integer seedNumber) {
		if (!seasonTeamRepository.existsBySeasonAndTeam(season, team)) {
			seasonTeamRepository.save(new SeasonTeam(season, team, seedNumber));
		}
	}

	private void seedTeamPlayers(Season season, Team team, String codePrefix, List<String> names) {
		for (int index = 0; index < names.size(); index++) {
			String playerCode = codePrefix + "_PLAYER_" + (index + 1);
			String playerName = names.get(index);
			Player player = playerRepository.findByPlayerCode(playerCode)
					.orElseGet(() -> playerRepository.save(new Player(playerCode, playerName, "All Rounder")));
			if (!teamPlayerRepository.existsBySeasonAndTeamAndPlayer(season, team, player)) {
				teamPlayerRepository.save(new TeamPlayer(season, team, player, index + 1));
			}
		}
	}

	private void match(Season season, Integer matchNumber, Team teamA, Team teamB, String venue,
			ZonedDateTime startTime, LookupValue status) {
		if (!leagueMatchRepository.existsBySeasonAndMatchNumber(season, matchNumber)) {
			leagueMatchRepository.save(new LeagueMatch(season, matchNumber, teamA, teamB, venue,
					startTime.toInstant(), startTime.minus(Duration.ofMinutes(60)).toInstant(), status));
		}
	}

	private record SeedContext(Role adminRole, Role userRole, LookupValue seasonActive, LookupValue matchScheduled) {
	}
}
