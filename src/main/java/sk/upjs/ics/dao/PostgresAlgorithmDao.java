package sk.upjs.ics.dao;

import org.springframework.jdbc.core.JdbcOperations;
import sk.upjs.ics.entity.Algorithm;

public class PostgresAlgorithmDao implements AlgorithmDao {
    private final JdbcOperations jdbcOperations;

    public PostgresAlgorithmDao(JdbcOperations jdbcOperations) {
        this.jdbcOperations = jdbcOperations;
    }
}
