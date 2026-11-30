package sk.upjs.ics.dao;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.datasource.DriverManagerDataSource;
import sk.upjs.ics.entity.Challenge;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class PostgresChallengeDaoTest {

    private PostgresChallengeDao challengeDao;

    @BeforeEach
    void setUp() {
        DriverManagerDataSource dataSource = new DriverManagerDataSource();
        dataSource.setUrl("jdbc:postgresql://localhost:5432/cryptoedu");
        dataSource.setUsername("cryptoedu");
        dataSource.setPassword("cryptoedu");
        JdbcTemplate jdbcTemplate = new JdbcTemplate(dataSource);
        challengeDao = new PostgresChallengeDao(jdbcTemplate);
    }

    @Test
    void testCreate() {
        Challenge challenge = new Challenge(null, 1L, "Cipher Text", "Plain Text", 3, 50);
        Challenge createdChallenge = challengeDao.create(challenge);
        assertNotNull(createdChallenge.id());
        assertEquals(challenge.cipherText(), createdChallenge.cipherText());
    }

    @Test
    void testFindById() {
        Challenge challenge = challengeDao.findById(1L);
        assertNotNull(challenge);
        assertEquals(1L, challenge.id());
    }

    @Test
    void testFindAll() {
        List<Challenge> challenges = challengeDao.findAll();
        assertFalse(challenges.isEmpty());
    }

    @Test
    void testUpdate() {
        Challenge challenge = challengeDao.findById(1L);
        Challenge updatedChallenge = new Challenge(challenge.id(), challenge.algorithmId(), "Updated Cipher", challenge.plainText(), challenge.difficultyLevel(), challenge.rewardPoints());
        Challenge result = challengeDao.update(updatedChallenge);
        assertEquals("Updated Cipher", result.cipherText());
    }

    @Test
    void testDelete() {
        Challenge challenge = challengeDao.findById(1L);
        Challenge deletedChallenge = challengeDao.delete(challenge);
        assertEquals(challenge.id(), deletedChallenge.id());
    }

    @Test
    void testFindByAlgorithmId() {
        List<Challenge> challenges = challengeDao.findByAlgorithmId(1L);
        assertFalse(challenges.isEmpty());
    }
}
