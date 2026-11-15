package sk.upjs.ics.dao;

import org.springframework.jdbc.core.JdbcOperations;
import sk.upjs.ics.entity.Challenge;

public class PostgresChallengeDao implements ChallengeDao {
    private final JdbcOperations jdbcOperations;

    public PostgresChallengeDao(JdbcOperations jdbcOperations) {
        this.jdbcOperations = jdbcOperations;
    }
}
