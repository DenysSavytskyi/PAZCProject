package sk.upjs.ics.dao;

import org.springframework.jdbc.core.JdbcOperations;
import sk.upjs.ics.entity.Lesson;

public class PostgresLessonDao implements LessonDao {
    private final JdbcOperations jdbcOperations;

    public PostgresLessonDao(JdbcOperations jdbcOperations) {
        this.jdbcOperations = jdbcOperations;
    }
}
