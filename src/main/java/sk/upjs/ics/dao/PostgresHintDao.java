package sk.upjs.ics.dao;

import org.springframework.jdbc.core.JdbcOperations;
import org.springframework.dao.EmptyResultDataAccessException;
import sk.upjs.ics.entity.Hint;
import sk.upjs.ics.exception.BadRequestException;
import sk.upjs.ics.exception.NotFoundException;

import java.util.List;

public class PostgresHintDao implements HintDao {
    private final JdbcOperations jdbcOperations;

    public PostgresHintDao(JdbcOperations jdbcOperations) {
        this.jdbcOperations = jdbcOperations;
    }

    @Override
    public Hint create(Hint hint) {
        if (hint == null) {
            throw new BadRequestException("Hint cannot be null");
        }
        if (hint.id() != null) {
            throw new BadRequestException("New hint cannot have an ID");
        }
        String sql = """
                INSERT INTO hint (challenge_id, hint_text, cost_points)
                 VALUES (?, ?, ?)
                 RETURNING *
                """;
        return jdbcOperations.queryForObject(sql, (rs, rowNum) -> Hint.fromResultSet(rs, ""),
                hint.challengeId(), hint.hintText(), hint.costPoints());
    }

    @Override
    public Hint findById(Long id) {
        String sql = "SELECT * FROM hint WHERE id = ?";
        try {
            return jdbcOperations.queryForObject(sql, (rs, rowNum) -> Hint.fromResultSet(rs, ""), id);
        } catch (EmptyResultDataAccessException e) {
            throw new NotFoundException("Hint with id " + id + " not found");
        }
    }

    @Override
    public List<Hint> findAll() {
        String sql = "SELECT * FROM hint ORDER BY id";
        return jdbcOperations.query(sql, (rs, rowNum) -> Hint.fromResultSet(rs, ""));
    }

    @Override
    public Hint update(Hint hint) {
        if (hint == null || hint.id() == null) {
            throw new BadRequestException("Hint or ID cannot be null");
        }
        String sql = """
                UPDATE hint
                 SET challenge_id = ?, hint_text = ?, cost_points = ?
                 WHERE id = ?
                 RETURNING *
                """;
        try {
            return jdbcOperations.queryForObject(sql, (rs, rowNum) -> Hint.fromResultSet(rs, ""),
                    hint.challengeId(), hint.hintText(), hint.costPoints(), hint.id());
        } catch (EmptyResultDataAccessException e) {
            throw new NotFoundException("Hint with id " + hint.id() + " not found");
        }
    }

    @Override
    public Hint delete(Hint hint) {
        if (hint == null || hint.id() == null) {
            throw new BadRequestException("Hint or ID cannot be null");
        }
        String sql = "DELETE FROM hint WHERE id = ? RETURNING *";
        try {
            return jdbcOperations.queryForObject(sql, (rs, rowNum) -> Hint.fromResultSet(rs, ""), hint.id());
        } catch (EmptyResultDataAccessException e) {
            throw new NotFoundException("Hint with id " + hint.id() + " not found");
        }
    }

    @Override
    public List<Hint> findByChallengeId(Long challengeId) {
        String sql = "SELECT * FROM hint WHERE challenge_id = ? ORDER BY cost_points, id";
        return jdbcOperations.query(sql, (rs, rowNum) -> Hint.fromResultSet(rs, ""), challengeId);
    }
}
