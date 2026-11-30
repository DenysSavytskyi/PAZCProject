package sk.upjs.ics.dao;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.datasource.DriverManagerDataSource;
import sk.upjs.ics.entity.User;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class PostgresUserDaoTest {

    private PostgresUserDao userDao;

    @BeforeEach
    void setUp() {
        DriverManagerDataSource dataSource = new DriverManagerDataSource();
        dataSource.setUrl("jdbc:postgresql://localhost:5432/cryptoedu");
        dataSource.setUsername("cryptoedu");
        dataSource.setPassword("cryptoedu");
        JdbcTemplate jdbcTemplate = new JdbcTemplate(dataSource);
        userDao = new PostgresUserDao(jdbcTemplate);
    }

    @Test
    void testCreate() {
        User user = new User(null, Map.of(), List.of(), "testuser", "hashedpassword", 0, OffsetDateTime.now(), false);
        User createdUser = userDao.create(user);
        assertNotNull(createdUser.id());
        assertEquals(user.username(), createdUser.username());
    }

    @Test
    void testFindById() {
        assertDoesNotThrow(() -> {
            User user = userDao.findById(1L);
            assertNotNull(user);
            assertEquals(1L, user.id());
        });
    }

    @Test
    void testFindByUsername() {
        assertDoesNotThrow(() -> {
            User user = userDao.findByUsername("admin");
            assertNotNull(user);
            assertEquals("admin", user.username());
        });
    }

    @Test
    void testFindAll() {
        var users = userDao.findAll();
        assertFalse(users.isEmpty());
    }

    @Test
    void testAddScore() {
        assertDoesNotThrow(() -> {
            userDao.addScore(1L, 10);
            User user = userDao.findById(1L);
            assertEquals(10, user.totalScore());
        });
    }

    @Test
    void testUnlockAchievement() {
        boolean unlocked = userDao.unlockAchievement(1L, 1L);
        assertTrue(unlocked);
    }

    @Test
    void testFindUnlockedAchievementIds() {
        Map<Long, OffsetDateTime> achievements = userDao.findUnlockedAchievementIds(1L);
        assertNotNull(achievements);
    }
}
