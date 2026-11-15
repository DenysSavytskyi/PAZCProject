package sk.upjs.ics.dao;

import org.springframework.jdbc.core.JdbcOperations;
import sk.upjs.ics.entity.Attempt;

public class PostgresAttemptDao implements AttemptDao {
    private final JdbcOperations jdbcOperations;

    public PostgresAttemptDao(JdbcOperations jdbcOperations) {
        this.jdbcOperations = jdbcOperations;
    }
}
