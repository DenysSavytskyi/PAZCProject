package sk.upjs.ics.dao;

import com.zaxxer.hikari.HikariDataSource;
import org.springframework.jdbc.core.JdbcOperations;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.datasource.DataSourceTransactionManager;
import org.springframework.transaction.support.TransactionTemplate;
import sk.upjs.ics.config.AppConfig;

import javax.sql.DataSource;

/** Factory pattern: the only place that knows how DAOs are created. Connection settings come from AppConfig. */
public enum DaoFactory {
    INSTANCE;

    private HikariDataSource dataSource;
    private JdbcOperations jdbcOperations;
    private TransactionTemplate transactionTemplate;
    private UserDao userDao;
    private LessonDao lessonDao;
    private AttemptDao attemptDao;
    private HintDao hintDao;
    private ChallengeDao challengeDao;
    private AchievementDao achievementDao;
    private AlgorithmDao algorithmDao;

    public synchronized DataSource getDataSource() {
        if (dataSource == null) {
            HikariDataSource ds = new HikariDataSource();      // internal connection pool (course requirement)
            ds.setJdbcUrl(AppConfig.jdbcUrl());
            ds.setUsername(AppConfig.dbUser());
            ds.setPassword(AppConfig.dbPassword());
            ds.setMaximumPoolSize(AppConfig.poolSize());
            dataSource = ds;
        }
        return dataSource;
    }

    public synchronized JdbcOperations getJdbcOperations() {
        if (jdbcOperations == null) {
            jdbcOperations = new JdbcTemplate(getDataSource());
        }
        return jdbcOperations;
    }

    /** For operations that must be atomic (e.g. "solve a challenge": attempt + score + achievements). */
    public synchronized TransactionTemplate getTransactionTemplate() {
        if (transactionTemplate == null) {
            transactionTemplate = new TransactionTemplate(new DataSourceTransactionManager(getDataSource()));
        }
        return transactionTemplate;
    }

    public synchronized UserDao getUserDao() {
        if (userDao == null) {
            userDao = new PostgresUserDao(getJdbcOperations());
        }
        return userDao;
    }

    public synchronized LessonDao getLessonDao() {
        if (lessonDao == null) {
            lessonDao = new PostgresLessonDao(getJdbcOperations());
        }
        return lessonDao;
    }

    public synchronized AttemptDao getAttemptDao() {
        if (attemptDao == null) {
            attemptDao = new PostgresAttemptDao(getJdbcOperations());
        }
        return attemptDao;
    }

    public synchronized HintDao getHintDao() {
        if (hintDao == null) {
            hintDao = new PostgresHintDao(getJdbcOperations());
        }
        return hintDao;
    }

    public synchronized ChallengeDao getChallengeDao() {
        if (challengeDao == null) {
            challengeDao = new PostgresChallengeDao(getJdbcOperations());
        }
        return challengeDao;
    }

    public synchronized AchievementDao getAchievementDao() {
        if (achievementDao == null) {
            achievementDao = new PostgresAchievementDao(getJdbcOperations());
        }
        return achievementDao;
    }

    public synchronized AlgorithmDao getAlgorithmDao() {
        if (algorithmDao == null) {
            algorithmDao = new PostgresAlgorithmDao(getJdbcOperations());
        }
        return algorithmDao;
    }

    /** Closes the connection pool (call from Application.stop()). */
    public synchronized void close() {
        if (dataSource != null) {
            dataSource.close();
            dataSource = null;
            jdbcOperations = null;
            transactionTemplate = null;
            userDao = null; lessonDao = null; attemptDao = null; hintDao = null;
            challengeDao = null; achievementDao = null; algorithmDao = null;
        }
    }
}
