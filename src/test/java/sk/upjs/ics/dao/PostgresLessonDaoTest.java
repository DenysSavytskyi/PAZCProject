package sk.upjs.ics.dao;

import com.zaxxer.hikari.HikariDataSource;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.jdbc.core.JdbcTemplate;
import sk.upjs.ics.TestFactory;
import sk.upjs.ics.entity.Algorithm;
import sk.upjs.ics.entity.AlgorithmType;
import sk.upjs.ics.entity.Lesson;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class PostgresLessonDaoTest {

    private PostgresLessonDao lessonDao;
    private JdbcTemplate jdbcTemplate;

    @BeforeEach
    void setUp() {
        var postgres = TestFactory.INSTANCE.getPostgres();
        HikariDataSource dataSource = new HikariDataSource();
        dataSource.setJdbcUrl(postgres.getJdbcUrl());
        dataSource.setUsername(postgres.getUsername());
        dataSource.setPassword(postgres.getPassword());
        jdbcTemplate = new JdbcTemplate(dataSource);
        lessonDao = new PostgresLessonDao(jdbcTemplate);
    }

    Lesson createLesson() {
        Algorithm algorithm = new Algorithm(null, "Caesar", AlgorithmType.SUBSTITUTION);
        Algorithm createdAlgorithm = new PostgresAlgorithmDao(jdbcTemplate).create(algorithm);
        Lesson lesson = new Lesson(null, createdAlgorithm.id(), "Description 1", "Content 1");
        return lessonDao.create(lesson);
    }

    Lesson updateLesson(Lesson lesson) {
        return lessonDao.update(new Lesson(lesson.id(), lesson.algorithmId(), "Updated Description", "Updated Content"));
    }

    Lesson findLessonById(Long id) {
        return lessonDao.findById(id);
    }

    List<Lesson> findAllLessons() {
        return lessonDao.findAll();
    }

    void deleteLesson(Lesson lesson) {
        lessonDao.delete(lesson);
    }
}
