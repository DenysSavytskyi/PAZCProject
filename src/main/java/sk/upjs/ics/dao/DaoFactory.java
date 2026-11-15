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
        ds.setMaximumPoolSize(Integer.getInteger(System.getenv("POOL_SIZE")));
        //ds.setDriverClassName("org.postgresql.ds.PGSimpleDataSource");
        //ds.setDriverClassName("com.impossibl.postgres.jdbc.PGDataSource");
        ds.setJdbcUrl(System.getenv("URL"));
        ds.setUsername(System.getenv("DATABASE_USER"));
        ds.setPassword(System.getenv("DATABASE_PASSWORD"));
        return ds;
    }

    public JdbcOperations getJdbcOperations() {
        if (this.jdbcOperations == null) {
            this.jdbcOperations = new JdbcTemplate(getDataSource()) {
            };
        }
        return this.jdbcOperations;
    }

    public AchievementDao getAchievementDao() {
        if (this.achievementDao == null) {
            this.achievementDao = new PostgresAchievementDao(getJdbcOperations());
        }
        return this.achievementDao;
    }
}
