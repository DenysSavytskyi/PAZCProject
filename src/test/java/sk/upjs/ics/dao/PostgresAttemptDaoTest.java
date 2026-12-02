package sk.upjs.ics.dao;

import com.zaxxer.hikari.HikariDataSource;
import org.junit.jupiter.api.BeforeEach;
import org.springframework.jdbc.core.JdbcTemplate;
import sk.upjs.ics.TestFactory;
import sk.upjs.ics.entity.Attempt;

class PostgresAttemptDaoTest {

    private PostgresAttemptDao attemptDao;

    @BeforeEach
    void setUp() {
        var postgres = TestFactory.INSTANCE.getPostgres();
        HikariDataSource dataSource = new HikariDataSource();
        dataSource.setJdbcUrl(postgres.getJdbcUrl());
        dataSource.setUsername(postgres.getUsername());
        dataSource.setPassword(postgres.getPassword());
        JdbcTemplate jdbcTemplate = new JdbcTemplate(dataSource);
        attemptDao = new PostgresAttemptDao(jdbcTemplate);
    }

    Attempt startAttempt(Long userId, Long challengeId) {
        return attemptDao.start(userId, challengeId);
    }

    void markAttemptSolved(Long attemptId, int score) {
        attemptDao.markSolved(attemptId, score);
    }
}