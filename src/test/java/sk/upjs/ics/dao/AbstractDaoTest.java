package sk.upjs.ics.dao;

import com.zaxxer.hikari.HikariDataSource;
import org.junit.jupiter.api.BeforeEach;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.datasource.DataSourceTransactionManager;
import org.springframework.transaction.support.TransactionTemplate;
import sk.upjs.ics.TestFactory;
import sk.upjs.ics.entity.*;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.Map;

/**
 * Base of every DAO / service test that needs a database. ONE PostgreSQL container for the whole test run
 * (TestFactory); the tables are emptied before every test, so the tests do not depend on each other.
 */
public abstract class AbstractDaoTest {

    protected static final HikariDataSource DATA_SOURCE = new HikariDataSource();
    protected static final JdbcTemplate JDBC;
    protected static final TransactionTemplate TRANSACTIONS;

    static {
        var postgres = TestFactory.INSTANCE.getPostgres();
        DATA_SOURCE.setJdbcUrl(postgres.getJdbcUrl());
        DATA_SOURCE.setUsername(postgres.getUsername());
        DATA_SOURCE.setPassword(postgres.getPassword());
        DATA_SOURCE.setMaximumPoolSize(4);
        JDBC = new JdbcTemplate(DATA_SOURCE);
        TRANSACTIONS = new TransactionTemplate(new DataSourceTransactionManager(DATA_SOURCE));
    }

    protected final UserDao userDao = new PostgresUserDao(JDBC);
    protected final AlgorithmDao algorithmDao = new PostgresAlgorithmDao(JDBC);
    protected final LessonDao lessonDao = new PostgresLessonDao(JDBC);
    protected final ChallengeDao challengeDao = new PostgresChallengeDao(JDBC);
    protected final HintDao hintDao = new PostgresHintDao(JDBC);
    protected final AttemptDao attemptDao = new PostgresAttemptDao(JDBC);
    protected final AchievementDao achievementDao = new PostgresAchievementDao(JDBC);

    @BeforeEach
    protected void cleanDatabase() {
        JDBC.execute("""
                TRUNCATE "user", algorithm, lesson, challenge, hint, attempt, achievement, user_achievement
                RESTART IDENTITY CASCADE
                """);
    }

    // ---- builders used by many tests
    protected User newUser(String username) {
        return userDao.create(new User(null, Map.of(), List.of(), username, "salt:hash", 0, OffsetDateTime.now(), false));
    }

    protected Algorithm newAlgorithm(String name, AlgorithmType type) {
        return algorithmDao.create(new Algorithm(null, name, type));
    }

    protected Challenge newChallenge(Algorithm algorithm, int difficulty, int reward) {
        return challengeDao.create(new Challenge(null, algorithm.id(), "KHOOR", "HELLO", difficulty, reward));
    }

    protected Achievement newAchievement(String name, String criteriaJson) {
        return achievementDao.create(new Achievement(null, name, "description", criteriaJson));
    }

    /** Creates an attempt and finishes it: solved=true -> solved, false -> unfinished, null -> left in progress. */
    protected Long attempt(User user, Challenge challenge, Boolean solved, int seconds) {
        var started = attemptDao.start(user.id(), challenge.id());
        if (Boolean.TRUE.equals(solved)) {
            attemptDao.markSolved(started.id(), seconds);
        } else if (Boolean.FALSE.equals(solved)) {
            attemptDao.markUnfinished(started.id(), seconds);
        }
        return started.id();
    }
}
