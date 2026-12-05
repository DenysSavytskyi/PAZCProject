package sk.upjs.ics.dao;

import org.springframework.jdbc.core.JdbcOperations;
import org.springframework.dao.EmptyResultDataAccessException;
import sk.upjs.ics.entity.Challenge;
import sk.upjs.ics.exception.BadRequestException;
import sk.upjs.ics.exception.NotFoundException;

import java.util.List;

public class PostgresChallengeDao implements ChallengeDao {
    private final JdbcOperations jdbcOperations;

    public PostgresChallengeDao(JdbcOperations jdbcOperations) {
        this.jdbcOperations = jdbcOperations;
    }

    @Override
    public Challenge create(Challenge challenge) {
        if (challenge == null) {
            throw new BadRequestException("Challenge cannot be null");
        }
        if (challenge.id() != null) {
            throw new BadRequestException("New challenge cannot have an ID");
        }
        String sql = """
                INSERT INTO challenge
                 (algorithm_id, cipher_text, plain_text, difficulty_level, reward_points)
                 VALUES (?, ?, ?, ?, ?)
                 RETURNING *
                """;
        return jdbcOperations.queryForObject(sql, (rs, rowNum) -> Challenge.fromResultSet(rs, ""),
                challenge.algorithmId(), challenge.cipherText(), challenge.plainText(), challenge.difficultyLevel(), challenge.rewardPoints());
    }

    @Override
    public Challenge findById(Long id) {
        String sql = "SELECT * FROM challenge WHERE id = ?";
        try {
            return jdbcOperations.queryForObject(sql, (rs, rowNum) -> Challenge.fromResultSet(rs, ""), id);
        } catch (EmptyResultDataAccessException e) {
            throw new NotFoundException("Challenge with id " + id + " not found");
        }
    }

    @Override
    public List<Challenge> findAll() {
        String sql = "SELECT * FROM challenge ORDER BY id";
        return jdbcOperations.query(sql, (rs, rowNum) -> Challenge.fromResultSet(rs, ""));
    }

    @Override
    public Challenge update(Challenge challenge) {
        if (challenge == null || challenge.id() == null) {
            throw new BadRequestException("Challenge or ID cannot be null");
        }
        String sql = """
                UPDATE challenge
                 SET algorithm_id = ?, cipher_text = ?, plain_text = ?, difficulty_level = ?, reward_points = ?
                 WHERE id = ?
                 RETURNING *
                """;
        try {
            return jdbcOperations.queryForObject(sql, (rs, rowNum) -> Challenge.fromResultSet(rs, ""),
                    challenge.algorithmId(), challenge.cipherText(), challenge.plainText(), challenge.difficultyLevel(), challenge.rewardPoints(), challenge.id());
        } catch (EmptyResultDataAccessException e) {
            throw new NotFoundException("Challenge with id " + challenge.id() + " not found");
        }
    }

    @Override
    public Challenge delete(Challenge challenge) {
        if (challenge == null || challenge.id() == null) {
            throw new BadRequestException("Challenge or ID cannot be null");
        }
        String sql = """
                DELETE FROM challenge
                 WHERE id = ?
                 RETURNING *
                """;
        try {
            return jdbcOperations.queryForObject(sql, (rs, rowNum) -> Challenge.fromResultSet(rs, ""), challenge.id());
        } catch (EmptyResultDataAccessException e) {
            throw new NotFoundException("Challenge with id " + challenge.id() + " not found");
        }
    }

    @Override
    public List<Challenge> findByAlgorithmId(Long algorithmId) {
        String sql = "SELECT * FROM challenge WHERE algorithm_id = ? ORDER BY difficulty_level, id";
        return jdbcOperations.query(sql, (rs, rowNum) -> Challenge.fromResultSet(rs, ""), algorithmId);
    }
}
