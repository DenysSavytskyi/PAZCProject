package sk.upjs.ics.dao;

import org.junit.jupiter.api.Test;
import sk.upjs.ics.entity.Algorithm;
import sk.upjs.ics.entity.AlgorithmType;
import sk.upjs.ics.entity.Lesson;
import sk.upjs.ics.exception.BadRequestException;
import sk.upjs.ics.exception.NotFoundException;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class PostgresLessonDaoTest extends AbstractDaoTest {

    @Test
    void createAndFindById() {
        Algorithm a = newAlgorithm("Caesar", AlgorithmType.SUBSTITUTION);
        Lesson created = lessonDao.create(new Lesson(null, a.id(), "How it works", "Shift every letter."));
        assertNotNull(created.id());
        assertEquals(created, lessonDao.findById(created.id()));
        assertEquals("Shift every letter.", created.contentText());
    }

    @Test
    void aLessonMayHaveNoAlgorithmAndNoText() {
        Lesson free = lessonDao.create(new Lesson(null, null, "Unlinked", null));
        assertNull(free.algorithmId());
        assertNull(free.contentText());
    }

    @Test
    void createRejectsNullEntityWithIdUnknownAlgorithmAndTooLongTitle() {
        assertThrows(BadRequestException.class, () -> lessonDao.create(null));
        assertThrows(BadRequestException.class, () -> lessonDao.create(new Lesson(1L, null, "T", "x")));
        assertThrows(BadRequestException.class, () -> lessonDao.create(new Lesson(null, 999L, "T", "x")));
        assertThrows(BadRequestException.class, () -> lessonDao.create(new Lesson(null, null, "T".repeat(31), "x")));
    }

    @Test
    void findByIdOfMissingIdThrowsNotFound() {
        assertThrows(NotFoundException.class, () -> lessonDao.findById(999L));
    }

    @Test
    void findByAlgorithmIdReturnsOnlyItsLessonsInOrderAndFindAllReturnsAll() {
        Algorithm a = newAlgorithm("A", AlgorithmType.STREAM);
        Algorithm b = newAlgorithm("B", AlgorithmType.STREAM);
        lessonDao.create(new Lesson(null, a.id(), "second", "x"));
        lessonDao.create(new Lesson(null, b.id(), "other", "x"));
        lessonDao.create(new Lesson(null, a.id(), "third", "x"));
        assertEquals(List.of("second", "third"), lessonDao.findByAlgorithmId(a.id()).stream().map(Lesson::title).toList());
        assertTrue(lessonDao.findByAlgorithmId(999L).isEmpty());
        assertEquals(List.of("second", "other", "third"), lessonDao.findAll().stream().map(Lesson::title).toList());
    }

    @Test
    void updateChangesEverything() {
        Algorithm a = newAlgorithm("A", AlgorithmType.STREAM);
        Algorithm b = newAlgorithm("B", AlgorithmType.STREAM);
        Lesson l = lessonDao.create(new Lesson(null, a.id(), "Old", "old"));
        Lesson updated = lessonDao.update(new Lesson(l.id(), b.id(), "New", "new text"));
        assertEquals(new Lesson(l.id(), b.id(), "New", "new text"), updated);
    }

    @Test
    void updateRejectsNullMissingIdUnknownIdAndUnknownAlgorithm() {
        Algorithm a = newAlgorithm("A", AlgorithmType.STREAM);
        Lesson l = lessonDao.create(new Lesson(null, a.id(), "T", "x"));
        assertThrows(BadRequestException.class, () -> lessonDao.update(null));
        assertThrows(BadRequestException.class, () -> lessonDao.update(new Lesson(null, a.id(), "T", "x")));
        assertThrows(NotFoundException.class, () -> lessonDao.update(new Lesson(999L, a.id(), "T", "x")));
        assertThrows(BadRequestException.class, () -> lessonDao.update(new Lesson(l.id(), 999L, "T", "x")));
    }

    @Test
    void deleteReturnsTheDeletedLesson() {
        Algorithm a = newAlgorithm("A", AlgorithmType.STREAM);
        Lesson l = lessonDao.create(new Lesson(null, a.id(), "T", "x"));
        assertEquals(l, lessonDao.delete(l));
        assertThrows(NotFoundException.class, () -> lessonDao.findById(l.id()));
    }

    @Test
    void deleteRejectsNullMissingIdAndUnknownId() {
        assertThrows(BadRequestException.class, () -> lessonDao.delete(null));
        assertThrows(BadRequestException.class, () -> lessonDao.delete(new Lesson(null, null, "T", "x")));
        assertThrows(NotFoundException.class, () -> lessonDao.delete(new Lesson(999L, null, "T", "x")));
    }
}
