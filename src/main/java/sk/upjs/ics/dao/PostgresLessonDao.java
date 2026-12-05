package sk.upjs.ics.dao;

import org.springframework.jdbc.core.JdbcOperations;
import org.springframework.dao.EmptyResultDataAccessException;
import sk.upjs.ics.entity.Lesson;
import sk.upjs.ics.exception.BadRequestException;
import sk.upjs.ics.exception.NotFoundException;

import java.util.List;

public class PostgresLessonDao implements LessonDao {
    private final JdbcOperations jdbcOperations;

    public PostgresLessonDao(JdbcOperations jdbcOperations) {
        this.jdbcOperations = jdbcOperations;
    }

    @Override
    public Lesson create(Lesson lesson) {
        if (lesson == null) {
            throw new BadRequestException("Lesson cannot be null");
        }
        if (lesson.id() != null) {
            throw new BadRequestException("New lesson cannot have an ID");
        }
        String sql = """
                INSERT INTO lesson (algorithm_id, title, content_text)
                 VALUES (?, ?, ?)
                 RETURNING *
                """;
        return jdbcOperations.queryForObject(sql, (rs, rowNum) -> Lesson.fromResultSet(rs, ""),
                lesson.algorithmId(), lesson.title(), lesson.contentText());
    }

    @Override
    public Lesson findById(Long id) {
        String sql = "SELECT * FROM lesson WHERE id = ?";
        try {
            return jdbcOperations.queryForObject(sql, (rs, rowNum) -> Lesson.fromResultSet(rs, ""), id);
        } catch (EmptyResultDataAccessException e) {
            throw new NotFoundException("Lesson with id " + id + " not found");
        }
    }

    @Override
    public List<Lesson> findAll() {
        String sql = "SELECT * FROM lesson ORDER BY id";
        return jdbcOperations.query(sql, (rs, rowNum) -> Lesson.fromResultSet(rs, ""));
    }

    @Override
    public Lesson update(Lesson lesson) {
        if (lesson == null || lesson.id() == null) {
            throw new BadRequestException("Lesson or ID cannot be null");
        }
        String sql = """
                UPDATE lesson
                 SET algorithm_id = ?, title = ?, content_text = ?
                 WHERE id = ?
                 RETURNING *
                """;
        try {
            return jdbcOperations.queryForObject(sql, (rs, rowNum) -> Lesson.fromResultSet(rs, ""),
                    lesson.algorithmId(), lesson.title(), lesson.contentText(), lesson.id());
        } catch (EmptyResultDataAccessException e) {
            throw new NotFoundException("Lesson with id " + lesson.id() + " not found");
        }
    }

    @Override
    public Lesson delete(Lesson lesson) {
        if (lesson == null || lesson.id() == null) {
            throw new BadRequestException("Lesson or ID cannot be null");
        }
        String sql = "DELETE FROM lesson WHERE id = ? RETURNING *";
        try {
            return jdbcOperations.queryForObject(sql, (rs, rowNum) -> Lesson.fromResultSet(rs, ""), lesson.id());
        } catch (EmptyResultDataAccessException e) {
            throw new NotFoundException("Lesson with id " + lesson.id() + " not found");
        }
    }

    @Override
    public List<Lesson> findByAlgorithmId(Long algorithmId) {
        String sql = "SELECT * FROM lesson WHERE algorithm_id = ? ORDER BY id";
        return jdbcOperations.query(sql, (rs, rowNum) -> Lesson.fromResultSet(rs, ""), algorithmId);
    }
}
