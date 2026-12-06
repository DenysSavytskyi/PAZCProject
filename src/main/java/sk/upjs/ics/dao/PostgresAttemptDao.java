package sk.upjs.ics.dao;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.jdbc.core.JdbcOperations;
import org.springframework.jdbc.core.RowMapper;
import sk.upjs.ics.entity.AlgorithmType;
import sk.upjs.ics.entity.Attempt;
import sk.upjs.ics.exception.BadRequestException;
import sk.upjs.ics.exception.NotFoundException;

import java.util.List;
import java.util.Set;

/**
 * is_successful: TRUE = solved, FALSE = the user left the challenge (markUnfinished),
 * NULL = still in progress (also what remains when the application was killed).
 * "Not solved" therefore means "is_successful IS NOT TRUE", and a challenge counts as solved
 * when AT LEAST ONE attempt of the user is TRUE.
 */
public class PostgresAttemptDao implements AttemptDao {

    private static final String COLUMNS = "id, challenge_id, is_successful, time_taken_seconds, attempt_date";

    private final JdbcOperations jdbcOperations;
    private final RowMapper<Attempt> rowMapper = (rs, rowNum) -> Attempt.fromResultSet(rs, "");

    public PostgresAttemptDao(JdbcOperations jdbcOperations) {
        this.jdbcOperations = jdbcOperations;
    }

    @Override
    public Attempt start(Long userId, Long challengeId) {
        if (userId == null || challengeId == null) {
            throw new BadRequestException("User ID and Challenge ID cannot be null");
        }
        String sql = "INSERT INTO attempt (user_id, challenge_id, time_taken_seconds) VALUES (?, ?, 0) RETURNING " + COLUMNS;
        try {
            return jdbcOperations.queryForObject(sql, rowMapper, userId, challengeId);
        } catch (DataIntegrityViolationException e) {
            throw new BadRequestException("Unknown user or challenge");
        }
    }

    @Override
    public void markSolved(Long attemptId, int seconds) {
        update("UPDATE attempt SET is_successful = TRUE, time_taken_seconds = ? WHERE id = ?", attemptId, seconds);
    }

    @Override
    public void markUnfinished(Long attemptId, int seconds) {
        update("UPDATE attempt SET is_successful = FALSE, time_taken_seconds = ? WHERE id = ?", attemptId, seconds);
    }

    private void update(String sql, Long attemptId, int seconds) {
        if (attemptId == null || seconds < 0) {
            throw new BadRequestException("Attempt id is required and time cannot be negative");
        }
        if (jdbcOperations.update(sql, seconds, attemptId) == 0) {
            throw new NotFoundException("Attempt with id " + attemptId + " not found");
        }
    }

    @Override
    public List<Attempt> findByUserId(Long userId) {
        return jdbcOperations.query("SELECT " + COLUMNS + " FROM attempt WHERE user_id = ? ORDER BY attempt_date DESC, id DESC",
                rowMapper, userId);
    }

    /** Challenges the user has tried (at least one attempt) but never solved. */
    @Override
    public Set<Long> findUnsolvedChallengeIds(Long userId) {
        String sql = """
                SELECT DISTINCT t.challenge_id FROM attempt t
                 WHERE t.user_id = ?
                   AND NOT EXISTS (SELECT 1 FROM attempt s
                                    WHERE s.user_id = t.user_id AND s.challenge_id = t.challenge_id AND s.is_successful = TRUE)
                """;
        return Set.copyOf(jdbcOperations.queryForList(sql, Long.class, userId));
    }

    @Override
    public Set<Long> findSolvedChallengeIds(Long userId) {
        String sql = "SELECT DISTINCT challenge_id FROM attempt WHERE user_id = ? AND is_successful = TRUE";
        return Set.copyOf(jdbcOperations.queryForList(sql, Long.class, userId));
    }

    /** Challenges that have an attempt still "in progress" (is_successful IS NULL) and are not solved. */
    @Override
    public Set<Long> findUnfinishedChallengeIds(Long userId) {
        String sql = """
                SELECT DISTINCT t.challenge_id FROM attempt t
                 WHERE t.user_id = ? AND t.is_successful IS NULL
                   AND NOT EXISTS (SELECT 1 FROM attempt s
                                    WHERE s.user_id = t.user_id AND s.challenge_id = t.challenge_id AND s.is_successful = TRUE)
                """;
        return Set.copyOf(jdbcOperations.queryForList(sql, Long.class, userId));
    }

    @Override
    public int countSolvedChallenges(Long userId) {
        String sql = "SELECT COUNT(DISTINCT challenge_id) FROM attempt WHERE user_id = ? AND is_successful = TRUE";
        Integer count = jdbcOperations.queryForObject(sql, Integer.class, userId);
        return count == null ? 0 : count;
    }

    @Override
    public int countSolvedChallengesByType(Long userId, AlgorithmType type) {
        String sql = """
                SELECT COUNT(DISTINCT c.id)
                  FROM attempt a
                  JOIN challenge c ON c.id = a.challenge_id
                  JOIN algorithm al ON al.id = c.algorithm_id
                 WHERE a.user_id = ? AND a.is_successful = TRUE AND al.type = ?::algorithm_type
                """;
        Integer count = jdbcOperations.queryForObject(sql, Integer.class, userId, type.name());
        return count == null ? 0 : count;
    }

    @Override
    public boolean existsSolvedWithinSeconds(Long userId, int maxSeconds) {
        String sql = """
                SELECT EXISTS (SELECT 1 FROM attempt
                                WHERE user_id = ? AND is_successful = TRUE AND time_taken_seconds <= ?)
                """;
        return Boolean.TRUE.equals(jdbcOperations.queryForObject(sql, Boolean.class, userId, maxSeconds));
    }

    @Override
    public boolean existsSolvedWithDifficultyAtLeast(Long userId, int minDifficulty) {
        String sql = """
                SELECT EXISTS (SELECT 1 FROM attempt a JOIN challenge c ON c.id = a.challenge_id
                                WHERE a.user_id = ? AND a.is_successful = TRUE AND c.difficulty_level >= ?)
                """;
        return Boolean.TRUE.equals(jdbcOperations.queryForObject(sql, Boolean.class, userId, minDifficulty));
    }

    @Override
    public Attempt findById(Long id) {
        List<Attempt> result = jdbcOperations.query("SELECT " + COLUMNS + " FROM attempt WHERE id = ?", rowMapper, id);
        if (result.isEmpty()) {
            throw new NotFoundException("Attempt with id " + id + " not found");
        }
        return result.getFirst();
    }

    @Override
    public List<Attempt> findAll() {
        return jdbcOperations.query("SELECT " + COLUMNS + " FROM attempt ORDER BY id", rowMapper);
    }
}
