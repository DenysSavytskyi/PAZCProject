package sk.upjs.ics.dao;

import org.springframework.jdbc.core.JdbcOperations;
import sk.upjs.ics.entity.Hint;

public class PostgresHintDao implements HintDao {
    private final JdbcOperations jdbcOperations;

    public PostgresHintDao(JdbcOperations jdbcOperations) {
        this.jdbcOperations = jdbcOperations;
    }
}
