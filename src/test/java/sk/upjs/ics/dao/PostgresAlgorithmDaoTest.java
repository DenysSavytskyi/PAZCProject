package sk.upjs.ics.dao;

import org.junit.jupiter.api.Test;
import sk.upjs.ics.entity.Algorithm;
import sk.upjs.ics.entity.AlgorithmType;
import sk.upjs.ics.entity.Lesson;
import sk.upjs.ics.exception.BadRequestException;
import sk.upjs.ics.exception.NotFoundException;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class PostgresAlgorithmDaoTest extends AbstractDaoTest {

    @Test
    void createReturnsTheSavedEntityWithGeneratedId() {
        Algorithm created = algorithmDao.create(new Algorithm(null, "Caesar Cipher", AlgorithmType.SUBSTITUTION));
        assertNotNull(created.id());
        assertEquals("Caesar Cipher", created.name());
        assertEquals(AlgorithmType.SUBSTITUTION, created.type());
        assertEquals(created, algorithmDao.findById(created.id()));
    }

    @Test
    void createRejectsNullEntityWithIdAndTooLongName() {
        assertThrows(BadRequestException.class, () -> algorithmDao.create(null));
        assertThrows(BadRequestException.class, () -> algorithmDao.create(new Algorithm(5L, "X", AlgorithmType.STREAM)));
        BadRequestException tooLong = assertThrows(BadRequestException.class,
                () -> algorithmDao.create(new Algorithm(null, "N".repeat(31), AlgorithmType.STREAM)));   // VARCHAR(30)
        assertNull(tooLong.messageKey());
    }

    @Test
    void findByIdOfMissingIdThrowsNotFound() {
        assertThrows(NotFoundException.class, () -> algorithmDao.findById(999L));
    }

    @Test
    void findAllIsSortedByName() {
        newAlgorithm("Vigenere", AlgorithmType.SUBSTITUTION);
        newAlgorithm("Atbash", AlgorithmType.SUBSTITUTION);
        newAlgorithm("RC4", AlgorithmType.STREAM);
        assertEquals(List.of("Atbash", "RC4", "Vigenere"), algorithmDao.findAll().stream().map(Algorithm::name).toList());
        assertTrue(algorithmDao.findAll().size() == 3);
    }

    @Test
    void findAllOfAnEmptyTableIsEmpty() {
        assertTrue(algorithmDao.findAll().isEmpty());
    }

    @Test
    void updateChangesNameAndType() {
        Algorithm a = newAlgorithm("Old", AlgorithmType.STREAM);
        Algorithm updated = algorithmDao.update(new Algorithm(a.id(), "New", AlgorithmType.TRANSPOSITION));
        assertEquals("New", updated.name());
        assertEquals(AlgorithmType.TRANSPOSITION, algorithmDao.findById(a.id()).type());
    }

    @Test
    void updateRejectsNullMissingIdAndUnknownId() {
        assertThrows(BadRequestException.class, () -> algorithmDao.update(null));
        assertThrows(BadRequestException.class, () -> algorithmDao.update(new Algorithm(null, "No id", AlgorithmType.STREAM)));
        assertThrows(NotFoundException.class, () -> algorithmDao.update(new Algorithm(999L, "Missing", AlgorithmType.STREAM)));
    }

    @Test
    void deleteReturnsTheDeletedEntityAndRemovesIt() {
        Algorithm a = newAlgorithm("Temp", AlgorithmType.STREAM);
        assertEquals(a, algorithmDao.delete(a));
        assertThrows(NotFoundException.class, () -> algorithmDao.findById(a.id()));
    }

    @Test
    void deleteRejectsNullMissingIdAndUnknownId() {
        assertThrows(BadRequestException.class, () -> algorithmDao.delete(null));
        assertThrows(BadRequestException.class, () -> algorithmDao.delete(new Algorithm(null, "No id", AlgorithmType.STREAM)));
        assertThrows(NotFoundException.class, () -> algorithmDao.delete(new Algorithm(999L, "Missing", AlgorithmType.STREAM)));
    }

    @Test
    void deleteIsRejectedWhileAChallengeUsesTheAlgorithm() {
        Algorithm a = newAlgorithm("Used", AlgorithmType.STREAM);
        newChallenge(a, 1, 10);
        BadRequestException e = assertThrows(BadRequestException.class, () -> algorithmDao.delete(a));
        assertEquals("admin.error.inUse", e.messageKey());          // ON DELETE RESTRICT
        assertEquals(a, algorithmDao.findById(a.id()));
    }

    @Test
    void deleteCascadesToLessons() {
        Algorithm a = newAlgorithm("WithLesson", AlgorithmType.STREAM);
        Lesson lesson = lessonDao.create(new Lesson(null, a.id(), "Intro", "text"));
        algorithmDao.delete(a);
        assertThrows(NotFoundException.class, () -> lessonDao.findById(lesson.id()));
    }
}
