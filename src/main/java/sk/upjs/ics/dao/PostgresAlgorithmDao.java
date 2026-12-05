package sk.upjs.ics.dao;

import org.springframework.jdbc.core.JdbcOperations;
import org.springframework.dao.EmptyResultDataAccessException;
import sk.upjs.ics.entity.Algorithm;
import sk.upjs.ics.entity.AlgorithmType;
import sk.upjs.ics.exception.BadRequestException;
import sk.upjs.ics.exception.NotFoundException;

import java.util.List;

public class PostgresAlgorithmDao implements AlgorithmDao {
    private final JdbcOperations jdbcOperations;

    public PostgresAlgorithmDao(JdbcOperations jdbcOperations) {
        this.jdbcOperations = jdbcOperations;
    }

    @Override
    public Algorithm create(Algorithm algorithm) {
        if (algorithm == null) {
            throw new BadRequestException("Algorithm cannot be null");
        }
        if (algorithm.id() != null) {
            throw new BadRequestException("New algorithm cannot have an ID");
        }
        String sql = """
                INSERT INTO algorithm (name, type) 
                VALUES (?, ?::algorithm_type) 
                RETURNING id, name, type
                """;
        return jdbcOperations.queryForObject(sql, (rs, rowNum) -> Algorithm.fromResultSet(rs, ""), algorithm.name(), algorithm.type().name());
    }

    @Override
    public Algorithm findById(Long algorithmId) {
        String sql = "SELECT id, name, type FROM algorithm WHERE id = ?";
        try {
            return jdbcOperations.queryForObject(sql, (rs, rowNum) -> Algorithm.fromResultSet(rs, ""), algorithmId);
        } catch (EmptyResultDataAccessException e) {
            throw new NotFoundException("Algorithm with id " + algorithmId + " not found");
        }
    }

    @Override
    public List<Algorithm> findAll() {
        String sql = "SELECT id, name, type FROM algorithm ORDER BY name";
        return jdbcOperations.query(sql, (rs, rowNum) -> Algorithm.fromResultSet(rs, ""));
    }

    @Override
    public Algorithm update(Algorithm algorithm) {
        if (algorithm == null || algorithm.id() == null) {
            throw new BadRequestException("Algorithm or ID cannot be null");
        }
        String sql = """
                UPDATE algorithm 
                SET name = ?, type = ?::algorithm_type 
                WHERE id = ? 
                RETURNING id, name, type
                """;
        try {
            return jdbcOperations.queryForObject(sql, (rs, rowNum) -> Algorithm.fromResultSet(rs, ""), algorithm.name(), algorithm.type().name(), algorithm.id());
        } catch (EmptyResultDataAccessException e) {
            throw new NotFoundException("Algorithm with id " + algorithm.id() + " not found");
        }
    }

    @Override
    public Algorithm delete(Algorithm algorithm) {
        if (algorithm == null || algorithm.id() == null) {
            throw new BadRequestException("Algorithm or ID cannot be null");
        }
        String sql = """
                DELETE FROM algorithm
                 WHERE id = ?
                 RETURNING id, name, type
                """;
        try {
            return jdbcOperations.queryForObject(sql, (rs, rowNum) -> Algorithm.fromResultSet(rs, ""), algorithm.id());
        } catch (EmptyResultDataAccessException e) {
            throw new NotFoundException("Algorithm with id " + algorithm.id() + " not found");
        }
    }
}
