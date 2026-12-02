package sk.upjs.ics.dao;

import org.springframework.jdbc.core.JdbcOperations;
import sk.upjs.ics.entity.Attempt;
import sk.upjs.ics.entity.AlgorithmType;
import sk.upjs.ics.exception.BadRequestException;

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
                 SET is_successful = false, time_taken_seconds = ?
                 WHERE id = ?
                """;
        jdbcOperations.update(sql, seconds, attemptId);
    }

    @Override
    public List<Attempt> findByUserId(Long userId) {
        String sql = "SELECT * FROM attempt WHERE user_id = ?";
        return jdbcOperations.query(sql, (rs, rowNum) -> Attempt.fromResultSet(rs, ""), userId);
    }

    @Override
    public Set<Long> findUnsolvedChallengeIds(Long userId) {
        String sql = "SELECT challenge_id FROM attempt WHERE user_id = ? AND is_successful = false";
        return Set.copyOf(jdbcOperations.queryForList(sql, Long.class, userId));
    }

    @Override
    public Set<Long> findSolvedChallengeIds(Long userId) {
        String sql = "SELECT challenge_id FROM attempt WHERE user_id = ? AND is_successful = true";
        return Set.copyOf(jdbcOperations.queryForList(sql, Long.class, userId));
    }

    @Override
    public Set<Long> findUnfinishedChallengeIds(Long userId) {
        String sql = "SELECT challenge_id FROM attempt WHERE user_id = ? AND is_successful IS NULL";
        return Set.copyOf(jdbcOperations.queryForList(sql, Long.class, userId));
    }

    @Override
    public int countSolvedChallenges(Long userId) {
        String sql = "SELECT COUNT(*) FROM attempt WHERE user_id = ? AND is_successful = true";
        return jdbcOperations.queryForObject(sql, Integer.class, userId);
    }

    @Override
    public int countSolvedChallengesByType(Long userId, AlgorithmType type) {
        String sql = """
                SELECT COUNT(*)
                 FROM attempt a
                 JOIN challenge c ON a.challenge_id = c.id
                 WHERE a.user_id = ? AND a.is_successful = true AND c.type = ?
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
                 WHERE a.user_id = ? AND a.is_successful = true AND c.difficulty >= ?)
                """;
        return jdbcOperations.queryForObject(sql, Boolean.class, userId, minDifficulty);
    }

    @Override
    public Attempt findById(Long id) {
        String sql = "SELECT * FROM attempt WHERE id = ?";
        return jdbcOperations.queryForObject(sql, (rs, rowNum) -> Attempt.fromResultSet(rs, ""), id);
    }

    @Override
    public List<Attempt> findAll() {
        String sql = "SELECT * FROM attempt";
        return jdbcOperations.query(sql, (rs, rowNum) -> Attempt.fromResultSet(rs, ""));
    }
}
