package sk.upjs.ics.dao;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.datasource.DriverManagerDataSource;
import sk.upjs.ics.entity.Lesson;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class PostgresLessonDaoTest {

    private PostgresLessonDao lessonDao;

    @BeforeEach
    void setUp() {
        DriverManagerDataSource dataSource = new DriverManagerDataSource();
        dataSource.setUrl("jdbc:postgresql://localhost:5432/cryptoedu");
        dataSource.setUsername("cryptoedu");
        dataSource.setPassword("cryptoedu");
        JdbcTemplate jdbcTemplate = new JdbcTemplate(dataSource);
        lessonDao = new PostgresLessonDao(jdbcTemplate);
    }

    @Test
    void testCreate() {
        Lesson lesson = new Lesson(null, 1L, "Lesson Title", "Lesson Text");
        Lesson createdLesson = lessonDao.create(lesson);
        assertNotNull(createdLesson.id());
        assertEquals(lesson.title(), createdLesson.title());
    }

    @Test
    void testFindById() {
        Lesson lesson = lessonDao.findById(1L);
        assertNotNull(lesson);
        assertEquals(1L, lesson.id());
    }

    @Test
    void testFindAll() {
        List<Lesson> lessons = lessonDao.findAll();
        assertFalse(lessons.isEmpty());
    }

    @Test
    void testUpdate() {
        Lesson lesson = lessonDao.findById(1L);
        Lesson updatedLesson = new Lesson(lesson.id(), lesson.algorithmId(), "Updated Title", lesson.text());
        Lesson result = lessonDao.update(updatedLesson);
        assertEquals("Updated Title", result.title());
    }

    @Test
    void testDelete() {
        Lesson lesson = lessonDao.findById(1L);
        Lesson deletedLesson = lessonDao.delete(lesson);
        assertEquals(lesson.id(), deletedLesson.id());
    }

    @Test
    void testFindByAlgorithmId() {
        List<Lesson> lessons = lessonDao.findByAlgorithmId(1L);
        assertFalse(lessons.isEmpty());
    }
}
