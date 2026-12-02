package sk.upjs.ics.dao;

import com.zaxxer.hikari.HikariDataSource;
import org.junit.jupiter.api.BeforeEach;
import org.springframework.jdbc.core.JdbcTemplate;
import sk.upjs.ics.TestFactory;
import sk.upjs.ics.entity.Challenge;

import java.util.List;

class PostgresChallengeDaoTest {

    private PostgresChallengeDao challengeDao;

    @BeforeEach
    void setUp() {
        var postgres = TestFactory.INSTANCE.getPostgres();
        HikariDataSource dataSource = new HikariDataSource();
        dataSource.setJdbcUrl(postgres.getJdbcUrl());
        dataSource.setUsername(postgres.getUsername());
        dataSource.setPassword(postgres.getPassword());
        JdbcTemplate jdbcTemplate = new JdbcTemplate(dataSource);
        challengeDao = new PostgresChallengeDao(jdbcTemplate);
    }

    Challenge createChallenge() {
        Challenge challenge = new Challenge(null, 1L, "Cipher Text", "Plain Text", 3, 50);
        return challengeDao.create(challenge);
    }

    List<Challenge> findAllChallenges() {
        return challengeDao.findAll();
    }
}
