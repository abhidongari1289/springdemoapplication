package com.familyleague;

import static org.assertj.core.api.Assertions.assertThat;

import java.sql.Connection;

import javax.sql.DataSource;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import com.familyleague.league.repository.LeagueRepository;
import com.familyleague.lookup.repository.LookupTypeRepository;
import com.familyleague.match.repository.LeagueMatchRepository;
import com.familyleague.notification.repository.EmailTemplateRepository;
import com.familyleague.player.repository.PlayerRepository;
import com.familyleague.prediction.repository.PredictionTypeRepository;
import com.familyleague.season.repository.SeasonRepository;
import com.familyleague.security.repository.RoleRepository;
import com.familyleague.team.repository.TeamRepository;

@SpringBootTest
class FamilyLeagueApplicationTests {

	@Autowired
	private DataSource dataSource;

	@Autowired
	private RoleRepository roleRepository;

	@Autowired
	private LookupTypeRepository lookupTypeRepository;

	@Autowired
	private PredictionTypeRepository predictionTypeRepository;

	@Autowired
	private EmailTemplateRepository emailTemplateRepository;

	@Autowired
	private LeagueRepository leagueRepository;

	@Autowired
	private SeasonRepository seasonRepository;

	@Autowired
	private TeamRepository teamRepository;

	@Autowired
	private PlayerRepository playerRepository;

	@Autowired
	private LeagueMatchRepository leagueMatchRepository;

	@Test
	void contextLoads() {
		assertThat(dataSource).isNotNull();
	}

	@Test
	void databaseConnectionWorks() throws Exception {
		try (Connection connection = dataSource.getConnection()) {
			assertThat(connection.isValid(2)).isTrue();
			assertThat(connection.getCatalog()).isEqualTo("familyleague");
		}
	}

	@Test
	void seedDataExists() {
		assertThat(roleRepository.count()).isGreaterThanOrEqualTo(2);
		assertThat(lookupTypeRepository.count()).isGreaterThanOrEqualTo(3);
		assertThat(predictionTypeRepository.count()).isGreaterThanOrEqualTo(4);
		assertThat(emailTemplateRepository.count()).isGreaterThanOrEqualTo(4);
		assertThat(leagueRepository.findByLeagueCode("FPL")).isPresent();
		assertThat(seasonRepository.findBySeasonCode("FPL_2026")).isPresent();
		assertThat(teamRepository.count()).isGreaterThanOrEqualTo(4);
		assertThat(playerRepository.count()).isGreaterThanOrEqualTo(12);
		assertThat(leagueMatchRepository.count()).isGreaterThanOrEqualTo(3);
	}

}
