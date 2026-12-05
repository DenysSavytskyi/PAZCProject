package sk.upjs.ics.dao;

import com.zaxxer.hikari.HikariDataSource;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeEach;
import org.springframework.jdbc.core.JdbcTemplate;
import sk.upjs.ics.TestFactory;
import sk.upjs.ics.entity.Achievement;
import sk.upjs.ics.entity.User;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class PostgresUserDaoTest {

    private PostgresUserDao userDao;
    private PostgresAchievementDao achievementDao;

    @BeforeEach
    void setUp() {
        var postgres = TestFactory.INSTANCE.getPostgres();
        HikariDataSource dataSource = new HikariDataSource();
        dataSource.setJdbcUrl(postgres.getJdbcUrl());
        dataSource.setUsername(postgres.getUsername());
        dataSource.setPassword(postgres.getPassword());
        JdbcTemplate jdbcTemplate = new JdbcTemplate(dataSource);
        userDao = new PostgresUserDao(jdbcTemplate);
        achievementDao = new PostgresAchievementDao(jdbcTemplate);
    }

    @Test
    void findByIdLoadsUnlockedAchievements() {
        String suffix = TestFactory.uniqueSuffix();
        User user = userDao.create(new User(
                null, Map.of(), List.of(), "user_" + suffix, "hash", 0, OffsetDateTime.now(), false));
        Achievement achievement = achievementDao.create(
                new Achievement(null, "achievement_" + suffix, "Description", "{}"));
        assertTrue(userDao.unlockAchievement(user.id(), achievement.id()));

        User loaded = userDao.findById(user.id());

        assertEquals("Description", loaded.achievements().keySet().iterator().next().description());
    }

    User createUser() {
        User user = new User(null, Map.of(), List.of(), "testuser", "hashedpassword", 0, OffsetDateTime.now(), false);
        return userDao.create(user);
    }

    User findUserById(Long id) {
        return userDao.findById(id);
    }
}
