package sk.upjs.ics.dao;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.jdbc.core.JdbcOperations;
import org.springframework.jdbc.core.ResultSetExtractor;
import org.springframework.jdbc.core.RowMapper;
import sk.upjs.ics.entity.Achievement;
import sk.upjs.ics.entity.Attempt;
import sk.upjs.ics.entity.User;
import sk.upjs.ics.exception.BadRequestException;
import sk.upjs.ics.exception.NotFoundException;

import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Reference implementation for the "difficult" DAO.
 * <p>
 * A User contains two collections (attempts, achievements). One JOIN would produce the Cartesian product
 * "attempts x achievements" and the record cannot be filled after construction, so a user is assembled from
 * THREE simple queries (users, attempts, achievements) that are grouped by user id in Java.
 */
public class PostgresUserDao implements UserDao {

    private final JdbcOperations jdbcOperations;

    public PostgresUserDao(JdbcOperations jdbcOperations) {
        this.jdbcOperations = jdbcOperations;
    }

    private static final String USER_SELECT = """
            SELECT u.id AS u_id, u.username AS u_username, u.password_hash AS u_password_hash,
                   u.total_score AS u_total_score, u.created_at AS u_created_at, u.is_admin AS u_is_admin
            FROM "user" u
            """;

    private static final String ATTEMPT_SELECT = """
            SELECT t.user_id AS at_user_id, t.id AS at_id, t.challenge_id AS at_challenge_id,
                   t.is_successful AS at_is_successful, t.time_taken_seconds AS at_time_taken_seconds,
                   t.attempt_date AS at_attempt_date
            FROM attempt t
            """;

    private static final String ACHIEVEMENT_SELECT = """
            SELECT ua.user_id AS ua_user_id, ua.unlocked_at AS ua_unlocked_at,
                   a.id AS ach_id, a.name AS ach_name, a.description AS ach_text, a.criteria AS ach_criteria
            FROM user_achievement ua
            JOIN achievement a ON a.id = ua.achievement_id
            """;

    private record UserRow(Long id, String username, String passwordHash, Integer totalScore,
                           OffsetDateTime createdAt, Boolean isAdmin) {
    }

    private record AttemptRow(Long userId, Attempt attempt) {
    }

    private record AchievementRow(Long userId, Achievement achievement, OffsetDateTime unlockedAt) {
    }

    private final RowMapper<UserRow> userRowMapper = (rs, i) -> new UserRow(
            rs.getLong("u_id"),
            rs.getString("u_username"),
            rs.getString("u_password_hash"),
            rs.getInt("u_total_score"),
            rs.getObject("u_created_at", OffsetDateTime.class),
            rs.getBoolean("u_is_admin"));

    private final RowMapper<AttemptRow> attemptRowMapper = (rs, i) -> new AttemptRow(
            rs.getLong("at_user_id"),
            new Attempt(
                    rs.getLong("at_id"),
                    rs.getLong("at_challenge_id"),
                    rs.getObject("at_is_successful", Boolean.class),
                    rs.getObject("at_time_taken_seconds", Integer.class),
                    rs.getObject("at_attempt_date", OffsetDateTime.class)));

    private final RowMapper<AchievementRow> achievementRowMapper = (rs, i) -> new AchievementRow(
            rs.getLong("ua_user_id"),
            Achievement.fromResultSet(rs, "ach_"),
            rs.getObject("ua_unlocked_at", OffsetDateTime.class));

    @Override
    public User create(User user) {
        if (user == null) {
            throw new BadRequestException("User cannot be null");
        }
        if (user.id() != null) {
            throw new BadRequestException("Created user cannot have id");
        }
        var sql = """
                INSERT INTO "user" (username, password_hash, is_admin)
                VALUES (?, ?, ?)
                RETURNING id
                """;
        try {
            Long id = jdbcOperations.queryForObject(sql, Long.class,
                    user.username(), user.passwordHash(), Boolean.TRUE.equals(user.isAdmin()));
            return findById(id);
        } catch (DuplicateKeyException e) {
            throw new BadRequestException("Username '" + user.username() + "' is already taken", "login.error.exists");
        } catch (DataIntegrityViolationException e) {
            throw new BadRequestException("Invalid user: " + e.getMostSpecificCause().getMessage());
        }
    }

    @Override
    public User findById(Long userId) throws NotFoundException {
        if (userId == null) {
            throw new BadRequestException("User id cannot be null");
        }
        var users = loadUsers(" WHERE u.id = ?", userId);
        if (users.isEmpty()) {
            throw new NotFoundException("User with id " + userId + " not found");
        }
        return users.getFirst();
    }

    @Override
    public User findByUsername(String username) throws NotFoundException {
        var users = loadUsers(" WHERE u.username = ?", username);
        if (users.isEmpty()) {
            throw new NotFoundException("User '" + username + "' not found");
        }
        return users.getFirst();
    }

    @Override
    public List<User> findAll() {
        return loadUsers("");
    }

    @Override
    public void addScore(Long userId, int delta) throws NotFoundException {
        int updated;
        try {
            // one atomic statement - never read, add in Java and write back
            updated = jdbcOperations.update(
                    "UPDATE \"user\" SET total_score = total_score + ? WHERE id = ?", delta, userId);
        } catch (DataIntegrityViolationException e) {
            throw new BadRequestException("Total score cannot become negative");
        }
        if (updated == 0) {
            throw new NotFoundException("User with id " + userId + " not found");
        }
    }

    @Override
    public boolean unlockAchievement(Long userId, Long achievementId) {
        try {
            // true only when the row was really inserted; a repeated unlock inserts nothing and returns false
            return jdbcOperations.update("""
                    INSERT INTO user_achievement (user_id, achievement_id)
                    VALUES (?, ?)
                    ON CONFLICT DO NOTHING
                    """, userId, achievementId) == 1;
        } catch (DataIntegrityViolationException e) {
            throw new BadRequestException("Unknown user or achievement");
        }
    }

    @Override
    public Map<Long, OffsetDateTime> findUnlockedAchievementIds(Long userId) {
        ResultSetExtractor<Map<Long, OffsetDateTime>> extractor = rs -> {
            var result = new LinkedHashMap<Long, OffsetDateTime>();
            while (rs.next()) {
                result.put(rs.getLong("achievement_id"), rs.getObject("unlocked_at", OffsetDateTime.class));
            }
            return Collections.unmodifiableMap(result);
        };
        return jdbcOperations.query("""
                SELECT achievement_id, unlocked_at
                FROM user_achievement
                WHERE user_id = ?
                ORDER BY unlocked_at, achievement_id
                """, extractor, userId);
    }

    /** Query 1: users; query 2: attempts of those users; query 3: achievements of those users. */
    private List<User> loadUsers(String where, Object... args) {
        List<UserRow> rows = jdbcOperations.query(USER_SELECT + where + " ORDER BY u.id", userRowMapper, args);
        if (rows.isEmpty()) {
            return List.of();
        }
        String in = String.join(", ", Collections.nCopies(rows.size(), "?"));
        Object[] ids = rows.stream().map(UserRow::id).toArray();

        Map<Long, List<Attempt>> attemptsByUser = new HashMap<>();
        for (AttemptRow row : jdbcOperations.query(
                ATTEMPT_SELECT + " WHERE t.user_id IN (" + in + ") ORDER BY t.attempt_date DESC, t.id DESC",
                attemptRowMapper, ids)) {
            attemptsByUser.computeIfAbsent(row.userId(), k -> new ArrayList<>()).add(row.attempt());
        }

        Map<Long, Map<Achievement, OffsetDateTime>> achievementsByUser = new HashMap<>();
        for (AchievementRow row : jdbcOperations.query(
                ACHIEVEMENT_SELECT + " WHERE ua.user_id IN (" + in + ") ORDER BY ua.unlocked_at, a.id",
                achievementRowMapper, ids)) {
            achievementsByUser.computeIfAbsent(row.userId(), k -> new LinkedHashMap<>())
                    .put(row.achievement(), row.unlockedAt());
        }

        return rows.stream()
                .map(r -> new User(
                        r.id(),
                        achievementsByUser.getOrDefault(r.id(), Map.of()),
                        attemptsByUser.getOrDefault(r.id(), List.of()),
                        r.username(), r.passwordHash(), r.totalScore(), r.createdAt(), r.isAdmin()))
                .toList();
    }
}
