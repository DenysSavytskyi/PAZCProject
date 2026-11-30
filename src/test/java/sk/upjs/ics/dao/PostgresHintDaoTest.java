package sk.upjs.ics.dao;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.datasource.DriverManagerDataSource;
import sk.upjs.ics.entity.Hint;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class PostgresHintDaoTest {

    private PostgresHintDao hintDao;

    @BeforeEach
    void setUp() {
        DriverManagerDataSource dataSource = new DriverManagerDataSource();
        dataSource.setUrl("jdbc:postgresql://localhost:5432/cryptoedu");
        dataSource.setUsername("cryptoedu");
        dataSource.setPassword("cryptoedu");
        JdbcTemplate jdbcTemplate = new JdbcTemplate(dataSource);
        hintDao = new PostgresHintDao(jdbcTemplate);
    }

    @Test
    void testCreate() {
        Hint hint = new Hint(null, 1L, "Hint Text", 10);
        Hint createdHint = hintDao.create(hint);
        assertNotNull(createdHint.id());
        assertEquals(hint.hintText(), createdHint.hintText());
    }

    @Test
    void testFindById() {
        Hint hint = hintDao.findById(1L);
        assertNotNull(hint);
        assertEquals(1L, hint.id());
    }

    @Test
    void testFindAll() {
        List<Hint> hints = hintDao.findAll();
        assertFalse(hints.isEmpty());
    }

    @Test
    void testUpdate() {
        Hint hint = hintDao.findById(1L);
        Hint updatedHint = new Hint(hint.id(), hint.challengeId(), "Updated Hint", hint.costPoints());
        Hint result = hintDao.update(updatedHint);
        assertEquals("Updated Hint", result.hintText());
    }

    @Test
    void testDelete() {
        Hint hint = hintDao.findById(1L);
        Hint deletedHint = hintDao.delete(hint);
        assertEquals(hint.id(), deletedHint.id());
    }

    @Test
    void testFindByChallengeId() {
        List<Hint> hints = hintDao.findByChallengeId(1L);
        assertFalse(hints.isEmpty());
    }
}
