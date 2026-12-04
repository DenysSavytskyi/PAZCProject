package sk.upjs.ics.dao;

import com.zaxxer.hikari.HikariDataSource;
import org.springframework.jdbc.core.JdbcOperations;
import org.springframework.jdbc.core.JdbcTemplate;
import sk.upjs.ics.config.AppConfig;

import javax.sql.DataSource;

public enum DaoFactory {
    INSTANCE;

    private UserDao userDao;
    private LessonDao lessonDao;
    private AttemptDao attemptDao;
    private HintDao hintDao;
    private ChallengeDao challengeDao;
    private AchievementDao achievementDao;
    private AlgorithmDao algorithmDao;
    private JdbcOperations jdbcOperations;
    private HikariDataSource dataSource;

    public DataSource getDataSource() {
        if (dataSource == null) {
            dataSource = new HikariDataSource();
            dataSource.setMaximumPoolSize(AppConfig.poolSize());
            dataSource.setJdbcUrl(AppConfig.jdbcUrl());
            dataSource.setUsername(AppConfig.dbUser());
            dataSource.setPassword(AppConfig.dbPassword());
        }
        return dataSource;
    }

    public JdbcOperations getJdbcOperations() {
        if (this.jdbcOperations == null) {
            this.jdbcOperations = new JdbcTemplate(getDataSource()) {
            };
        }
        return this.jdbcOperations;
    }

    public UserDao getUserDao() {
        if (this.userDao == null) {
            this.userDao = new PostgresUserDao(getJdbcOperations());
        }
        return this.userDao;
    }

    public LessonDao getLessonDao() {
        if (this.lessonDao == null) {
            this.lessonDao = new PostgresLessonDao(getJdbcOperations());
        }
        return this.lessonDao;
    }

    public AttemptDao getAttemptDao() {
        if (this.attemptDao == null) {
            this.attemptDao = new PostgresAttemptDao(getJdbcOperations());
        }
        return this.attemptDao;
    }

    public HintDao getHintDao() {
        if (this.hintDao == null) {
            this.hintDao = new PostgresHintDao(getJdbcOperations());
        }
        return this.hintDao;
    }

    public ChallengeDao getChallengeDao() {
        if (this.challengeDao == null) {
            this.challengeDao = new PostgresChallengeDao(getJdbcOperations());
        }
        return this.challengeDao;
    }

    public AchievementDao getAchievementDao() {
        if (this.achievementDao == null) {
            this.achievementDao = new PostgresAchievementDao(getJdbcOperations());
        }
        return this.achievementDao;
    }

    public AlgorithmDao getAlgorithmDao() {
        if (this.algorithmDao == null) {
            this.algorithmDao = new PostgresAlgorithmDao(getJdbcOperations());
        }
        return this.algorithmDao;
    }

    public void close() {
        if (dataSource != null) {
            dataSource.close();
            dataSource = null;
            jdbcOperations = null;
            userDao = null;
            lessonDao = null;
            attemptDao = null;
            hintDao = null;
            challengeDao = null;
            achievementDao = null;
            algorithmDao = null;
        }
    }
}
