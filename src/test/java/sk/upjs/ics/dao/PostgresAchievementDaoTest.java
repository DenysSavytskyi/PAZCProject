package sk.upjs.ics.dao;

import com.zaxxer.hikari.HikariDataSource;
import org.junit.jupiter.api.BeforeEach;
import org.springframework.jdbc.core.JdbcTemplate;
import sk.upjs.ics.TestFactory;
import sk.upjs.ics.entity.Achievement;

class PostgresAchievementDaoTest {

    private PostgresAchievementDao achievementDao;

    @BeforeEach
    void setUp() {
        var postgres = TestFactory.INSTANCE.getPostgres();
        HikariDataSource dataSource = new HikariDataSource();
        dataSource.setJdbcUrl(postgres.getJdbcUrl());
        dataSource.setUsername(postgres.getUsername());
        dataSource.setPassword(postgres.getPassword());
        JdbcTemplate jdbcTemplate = new JdbcTemplate(dataSource);
        achievementDao = new PostgresAchievementDao(jdbcTemplate);
    }

    Achievement createAchievement() {
        Achievement achievement = new Achievement(null, "First", "First solve", "{}");
        return achievementDao.create(achievement);
    }

    Achievement findAchievementById(Long id) {
        return achievementDao.findById(id);
    }
}
