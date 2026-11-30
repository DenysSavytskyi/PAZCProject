package sk.upjs.ics.dao;

import com.zaxxer.hikari.HikariDataSource;
import org.springframework.jdbc.core.JdbcOperations;
import org.springframework.jdbc.core.JdbcTemplate;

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

    public DataSource getDataSource() {
        final HikariDataSource ds = new HikariDataSource();
        ds.setMaximumPoolSize(Integer.getInteger(System.getenv("POOL_SIZE"))==null? 5: Integer.getInteger(System.getenv("POOL_SIZE")));
        //ds.setDriverClassName("org.postgresql.ds.PGSimpleDataSource");
        //ds.setDriverClassName("com.impossibl.postgres.jdbc.PGDataSource");
        ds.setJdbcUrl(System.getenv("URL")==null? "jdbc:postgresql://localhost:5432/db": System.getenv("URL"));
        ds.setUsername(System.getenv("DATABASE_USER")==null? "cryptoedu": System.getenv("DATABASE_USER"));
        ds.setPassword(System.getenv("DATABASE_PASSWORD")==null? "cryptoedu": System.getenv("DATABASE_PASSWORD"));
        return ds;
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
}
