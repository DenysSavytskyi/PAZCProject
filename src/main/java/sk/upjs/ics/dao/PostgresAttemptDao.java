package sk.upjs.ics.dao;

import org.springframework.jdbc.core.JdbcOperations;
import org.springframework.dao.EmptyResultDataAccessException;
import sk.upjs.ics.entity.Attempt;
import sk.upjs.ics.entity.AlgorithmType;
import sk.upjs.ics.exception.BadRequestException;
import sk.upjs.ics.exception.NotFoundException;

import java.util.List;
import java.util.Set;

public class PostgresAttemptDao implements AttemptDao {
    private final JdbcOperations jdbcOperations;

    public PostgresAttemptDao(JdbcOperations jdbcOperations) {
        this.jdbcOperations = jdbcOperations;
    }

    @Override
    public Attempt start(Long userId, Long challengeId) {
        if (userId == null || challengeId == null) {
            throw new BadRequestException("User ID and Challenge ID cannot be null");
        }
        String sql = """
                INSERT INTO attempt (user_id, challenge_id)
                 VALUES (?, ?)
                 RETURNING *
                """;
        return jdbcOperations.queryForObject(sql, (rs, rowNum) -> Attempt.fromResultSet(rs, ""), userId, challengeId);
    }

    @Override
    public void markSolved(Long attemptId, int seconds) {
        String sql = """
                UPDATE attempt
                 SET is_successful = true, time_taken_seconds = ?
                 WHERE id = ?
                """;
        jdbcOperations.update(sql, seconds, attemptId);
    }

    @Override
    public void markUnfinished(Long attemptId, int seconds) {
        String sql = """
                UPDATE attempt
                 SET time_taken_seconds = ?
                 WHERE id = ?
                """;
        jdbcOperations.update(sql, seconds, attemptId);
    }

    @Override
    public List<Attempt> findByUserId(Long userId) {
        String sql = "SELECT * FROM attempt WHERE user_id = ? ORDER BY attempt_date DESC, id DESC";
        return jdbcOperations.query(sql, (rs, rowNum) -> Attempt.fromResultSet(rs, ""), userId);
    }

    @Override
    public Set<Long> findUnsolvedChallengeIds(Long userId) {
        String sql = """
                SELECT c.id
                 FROM challenge c
                 WHERE NOT EXISTS (
                    SELECT 1 FROM attempt t
                    WHERE t.challenge_id = c.id AND t.user_id = ? AND t.is_successful = true
                 )
                """;
        return Set.copyOf(jdbcOperations.queryForList(sql, Long.class, userId));
    }

    @Override
    public Set<Long> findSolvedChallengeIds(Long userId) {
        String sql = "SELECT DISTINCT challenge_id FROM attempt WHERE user_id = ? AND is_successful = true";
        return Set.copyOf(jdbcOperations.queryForList(sql, Long.class, userId));
    }

    @Override
    public Set<Long> findUnfinishedChallengeIds(Long userId) {
        String sql = """
                SELECT DISTINCT t.challenge_id FROM attempt t
                 WHERE t.user_id = ? AND t.is_successful IS NULL
                   AND NOT EXISTS (
                       SELECT 1 FROM attempt s
                       WHERE s.user_id = t.user_id AND s.challenge_id = t.challenge_id
                         AND s.is_successful = true
                   )
                """;
        return Set.copyOf(jdbcOperations.queryForList(sql, Long.class, userId));
    }

    @Override
    public int countSolvedChallenges(Long userId) {
        String sql = "SELECT COUNT(DISTINCT challenge_id) FROM attempt WHERE user_id = ? AND is_successful = true";
        return jdbcOperations.queryForObject(sql, Integer.class, userId);
    }

    @Override
    public int countSolvedChallengesByType(Long userId, AlgorithmType type) {
        String sql = """
                SELECT COUNT(DISTINCT a.challenge_id)
                 FROM attempt a
                 JOIN challenge c ON a.challenge_id = c.id
                 JOIN algorithm alg ON c.algorithm_id = alg.id
                 WHERE a.user_id = ? AND a.is_successful = true AND alg.type = ?::algorithm_type
                """;
        return jdbcOperations.queryForObject(sql, Integer.class, userId, type.name());
    }

    @Override
    public boolean existsSolvedWithinSeconds(Long userId, int maxSeconds) {
        String sql = """
                SELECT EXISTS
                 (SELECT 1 FROM attempt
                 WHERE user_id = ? AND is_successful = true AND time_taken_seconds <= ?)
                """;
        return jdbcOperations.queryForObject(sql, Boolean.class, userId, maxSeconds);
    }

    @Override
    public boolean existsSolvedWithDifficultyAtLeast(Long userId, int minDifficulty) {
        String sql = """
                SELECT EXISTS
                 (SELECT 1 FROM attempt a
                 JOIN challenge c ON a.challenge_id = c.id
                 WHERE a.user_id = ? AND a.is_successful = true AND c.difficulty_level >= ?)
                """;
        return jdbcOperations.queryForObject(sql, Boolean.class, userId, minDifficulty);
    }

    @Override
    public Attempt findById(Long id) {
        String sql = "SELECT * FROM attempt WHERE id = ?";
        try {
            return jdbcOperations.queryForObject(sql, (rs, rowNum) -> Attempt.fromResultSet(rs, ""), id);
        } catch (EmptyResultDataAccessException e) {
            throw new NotFoundException("Attempt with id " + id + " not found");
        }
    }

    @Override
    public List<Attempt> findAll() {
        String sql = "SELECT * FROM attempt ORDER BY attempt_date DESC, id DESC";
        return jdbcOperations.query(sql, (rs, rowNum) -> Attempt.fromResultSet(rs, ""));
    }
}
