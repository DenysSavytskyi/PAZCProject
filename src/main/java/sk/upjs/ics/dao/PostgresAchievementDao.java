package sk.upjs.ics.dao;

import org.springframework.jdbc.core.JdbcOperations;
import org.springframework.dao.EmptyResultDataAccessException;
import sk.upjs.ics.entity.Achievement;
import sk.upjs.ics.exception.BadRequestException;
import sk.upjs.ics.exception.NotFoundException;

import java.util.List;

public class PostgresAchievementDao implements AchievementDao {
    private final JdbcOperations jdbcOperations;

    public PostgresAchievementDao(JdbcOperations jdbcOperations) {
        this.jdbcOperations = jdbcOperations;
    }

    @Override
    public Achievement create(Achievement achievement) {
        if (achievement == null) {
            throw new BadRequestException("Achievement cannot be null");
        }
        if (achievement.id() != null) {
            throw new BadRequestException("New achievement cannot have an ID");
        }
        String sql = """
                INSERT INTO achievement (name, description, criteria)
                 VALUES (?, ?, ?::jsonb)
                 RETURNING id, name, description, criteria
                """;
        return jdbcOperations.queryForObject(sql, (rs, rowNum) -> Achievement.fromResultSet(rs, ""), achievement.name(), achievement.description(), achievement.criteria());
    }

    @Override
    public Achievement findById(Long id) {
        String sql = "SELECT id, name, description, criteria FROM achievement WHERE id = ?";
        try {
            return jdbcOperations.queryForObject(sql, (rs, rowNum) -> Achievement.fromResultSet(rs, ""), id);
        } catch (EmptyResultDataAccessException e) {
            throw new NotFoundException("Achievement with id " + id + " not found");
        }
    }

    @Override
    public List<Achievement> findAll() {
        String sql = "SELECT id, name, description, criteria FROM achievement ORDER BY id";
        return jdbcOperations.query(sql, (rs, rowNum) -> Achievement.fromResultSet(rs, ""));
    }

    @Override
    public Achievement update(Achievement achievement) {
        if (achievement == null || achievement.id() == null) {
            throw new BadRequestException("Achievement or ID cannot be null");
        }
        String sql = """
                UPDATE achievement
                 SET name = ?, description = ?, criteria = ?::jsonb
                 WHERE id = ?
                 RETURNING id, name, description, criteria
                """;
        try {
            return jdbcOperations.queryForObject(sql, (rs, rowNum) -> Achievement.fromResultSet(rs, ""), achievement.name(), achievement.description(), achievement.criteria(), achievement.id());
        } catch (EmptyResultDataAccessException e) {
            throw new NotFoundException("Achievement with id " + achievement.id() + " not found");
        }
    }

    @Override
    public Achievement delete(Achievement achievement) {
        if (achievement == null || achievement.id() == null) {
            throw new BadRequestException("Achievement or ID cannot be null");
        }
        String sql = """
                DELETE FROM achievement
                 WHERE id = ?
                 RETURNING id, name, description, criteria
                """;
        try {
            return jdbcOperations.queryForObject(sql, (rs, rowNum) -> Achievement.fromResultSet(rs, ""), achievement.id());
        } catch (EmptyResultDataAccessException e) {
            throw new NotFoundException("Achievement with id " + achievement.id() + " not found");
        }
    }
}
