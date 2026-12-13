package sk.upjs.ics.dao;

import org.junit.jupiter.api.Test;
import sk.upjs.ics.entity.AlgorithmType;
import sk.upjs.ics.entity.Challenge;
import sk.upjs.ics.entity.Hint;
import sk.upjs.ics.exception.BadRequestException;
import sk.upjs.ics.exception.NotFoundException;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class PostgresHintDaoTest extends AbstractDaoTest {

    private Challenge challenge() {
        return newChallenge(newAlgorithm("A", AlgorithmType.STREAM), 1, 10);
    }

    @Test
    void createAndFindById() {
        Challenge c = challenge();
        Hint created = hintDao.create(new Hint(null, c.id(), "Try shift 3", 5));
        assertNotNull(created.id());
        assertEquals(created, hintDao.findById(created.id()));
        assertEquals(5, created.costPoints());
        assertEquals("Try shift 3", created.hintText());
    }

    @Test
    void createRejectsNullEntityWithIdUnknownChallengeAndNegativeCost() {
        Challenge c = challenge();
        assertThrows(BadRequestException.class, () -> hintDao.create(null));
        assertThrows(BadRequestException.class, () -> hintDao.create(new Hint(7L, c.id(), "x", 1)));
        assertThrows(BadRequestException.class, () -> hintDao.create(new Hint(null, 999L, "x", 1)));
        assertThrows(BadRequestException.class, () -> hintDao.create(new Hint(null, c.id(), "x", -1)));
    }

    @Test
    void findByIdOfMissingIdThrowsNotFound() {
        assertThrows(NotFoundException.class, () -> hintDao.findById(999L));
    }

    @Test
    void findByChallengeIdIsSortedByCostThenIdAndFindAllReturnsAll() {
        Challenge c = challenge();
        Challenge other = challenge();
        hintDao.create(new Hint(null, c.id(), "expensive", 30));
        hintDao.create(new Hint(null, other.id(), "other", 1));
        hintDao.create(new Hint(null, c.id(), "cheap", 5));
        assertEquals(List.of("cheap", "expensive"), hintDao.findByChallengeId(c.id()).stream().map(Hint::hintText).toList());
        assertEquals(List.of("expensive", "other", "cheap"), hintDao.findAll().stream().map(Hint::hintText).toList());
        assertTrue(hintDao.findByChallengeId(999L).isEmpty());
    }

    @Test
    void updateChangesTextCostAndChallenge() {
        Challenge c = challenge();
        Challenge d = challenge();
        Hint h = hintDao.create(new Hint(null, c.id(), "old", 5));
        assertEquals(new Hint(h.id(), d.id(), "new", 9), hintDao.update(new Hint(h.id(), d.id(), "new", 9)));
    }

    @Test
    void updateRejectsNullMissingIdUnknownIdAndInvalidCost() {
        Challenge c = challenge();
        Hint h = hintDao.create(new Hint(null, c.id(), "old", 5));
        assertThrows(BadRequestException.class, () -> hintDao.update(null));
        assertThrows(BadRequestException.class, () -> hintDao.update(new Hint(null, c.id(), "x", 1)));
        assertThrows(NotFoundException.class, () -> hintDao.update(new Hint(999L, c.id(), "x", 1)));
        assertThrows(BadRequestException.class, () -> hintDao.update(new Hint(h.id(), c.id(), "x", -3)));
    }

    @Test
    void deleteReturnsTheHint() {
        Challenge c = challenge();
        Hint h = hintDao.create(new Hint(null, c.id(), "bye", 5));
        assertEquals(h, hintDao.delete(h));
        assertThrows(NotFoundException.class, () -> hintDao.findById(h.id()));
    }

    @Test
    void deleteRejectsNullMissingIdAndUnknownId() {
        Challenge c = challenge();
        assertThrows(BadRequestException.class, () -> hintDao.delete(null));
        assertThrows(BadRequestException.class, () -> hintDao.delete(new Hint(null, c.id(), "x", 1)));
        assertThrows(NotFoundException.class, () -> hintDao.delete(new Hint(999L, c.id(), "x", 1)));
    }
}
