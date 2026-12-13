package sk.upjs.ics.dao;

import org.junit.jupiter.api.Test;
import sk.upjs.ics.entity.Algorithm;
import sk.upjs.ics.entity.AlgorithmType;
import sk.upjs.ics.entity.Challenge;
import sk.upjs.ics.entity.Hint;
import sk.upjs.ics.exception.BadRequestException;
import sk.upjs.ics.exception.NotFoundException;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class PostgresChallengeDaoTest extends AbstractDaoTest {

    @Test
    void createAndFindById() {
        Algorithm a = newAlgorithm("Caesar", AlgorithmType.SUBSTITUTION);
        Challenge created = challengeDao.create(new Challenge(null, a.id(), "KHOOR", "HELLO", 2, 80));
        assertNotNull(created.id());
        assertEquals(created, challengeDao.findById(created.id()));
        assertEquals(2, created.difficultyLevel());
        assertEquals(80, created.rewardPoints());
        assertEquals("KHOOR", created.cipherText());
        assertEquals("HELLO", created.plainText());
    }

    @Test
    void createRejectsNullEntityWithIdOutOfRangeValuesAndUnknownAlgorithm() {
        Algorithm a = newAlgorithm("A", AlgorithmType.STREAM);
        assertThrows(BadRequestException.class, () -> challengeDao.create(null));
        assertThrows(BadRequestException.class, () -> challengeDao.create(new Challenge(3L, a.id(), "c", "p", 1, 10)));
        assertThrows(BadRequestException.class, () -> challengeDao.create(new Challenge(null, a.id(), "c", "p", 9, 10)));   // CHECK 1..5
        assertThrows(BadRequestException.class, () -> challengeDao.create(new Challenge(null, a.id(), "c", "p", 1, -5)));   // CHECK >= 0
        assertThrows(BadRequestException.class, () -> challengeDao.create(new Challenge(null, 999L, "c", "p", 1, 10)));     // FK
    }

    @Test
    void findByIdOfMissingIdThrowsNotFound() {
        assertThrows(NotFoundException.class, () -> challengeDao.findById(999L));
    }

    @Test
    void findByAlgorithmIdIsSortedByDifficultyThenIdAndFindAllByIdOrder() {
        Algorithm a = newAlgorithm("A", AlgorithmType.STREAM);
        Algorithm b = newAlgorithm("B", AlgorithmType.STREAM);
        Challenge hard = newChallenge(a, 4, 100);
        Challenge easy = newChallenge(a, 1, 10);
        Challenge other = newChallenge(b, 2, 20);
        Challenge easy2 = newChallenge(a, 1, 15);
        assertEquals(List.of(easy.id(), easy2.id(), hard.id()), challengeDao.findByAlgorithmId(a.id()).stream().map(Challenge::id).toList());
        assertEquals(List.of(hard.id(), easy.id(), other.id(), easy2.id()), challengeDao.findAll().stream().map(Challenge::id).toList());
        assertTrue(challengeDao.findByAlgorithmId(999L).isEmpty());
    }

    @Test
    void updateChangesEverything() {
        Algorithm a = newAlgorithm("A", AlgorithmType.STREAM);
        Algorithm b = newAlgorithm("B", AlgorithmType.STREAM);
        Challenge c = newChallenge(a, 1, 10);
        Challenge updated = challengeDao.update(new Challenge(c.id(), b.id(), "NEW", "OLD", 3, 33));
        assertEquals(new Challenge(c.id(), b.id(), "NEW", "OLD", 3, 33), updated);
    }

    @Test
    void updateRejectsNullMissingIdUnknownIdAndInvalidValues() {
        Algorithm a = newAlgorithm("A", AlgorithmType.STREAM);
        Challenge c = newChallenge(a, 1, 10);
        assertThrows(BadRequestException.class, () -> challengeDao.update(null));
        assertThrows(BadRequestException.class, () -> challengeDao.update(new Challenge(null, a.id(), "c", "p", 1, 1)));
        assertThrows(NotFoundException.class, () -> challengeDao.update(new Challenge(999L, a.id(), "c", "p", 1, 1)));
        assertThrows(BadRequestException.class, () -> challengeDao.update(new Challenge(c.id(), a.id(), "c", "p", 0, 1)));
    }

    @Test
    void deleteReturnsTheChallengeAndCascadesToHintsAndAttempts() {
        Algorithm a = newAlgorithm("A", AlgorithmType.STREAM);
        Challenge c = newChallenge(a, 1, 10);
        Hint hint = hintDao.create(new Hint(null, c.id(), "hint", 5));
        Long attemptId = attempt(newUser("tester"), c, true, 10);

        assertEquals(c, challengeDao.delete(c));

        assertThrows(NotFoundException.class, () -> challengeDao.findById(c.id()));
        assertThrows(NotFoundException.class, () -> hintDao.findById(hint.id()));
        assertThrows(NotFoundException.class, () -> attemptDao.findById(attemptId));
    }

    @Test
    void deleteRejectsNullMissingIdAndUnknownId() {
        Algorithm a = newAlgorithm("A", AlgorithmType.STREAM);
        assertThrows(BadRequestException.class, () -> challengeDao.delete(null));
        assertThrows(BadRequestException.class, () -> challengeDao.delete(new Challenge(null, a.id(), "c", "p", 1, 1)));
        assertThrows(NotFoundException.class, () -> challengeDao.delete(new Challenge(999L, a.id(), "c", "p", 1, 1)));
    }
}
