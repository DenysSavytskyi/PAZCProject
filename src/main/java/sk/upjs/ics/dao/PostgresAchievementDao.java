package sk.upjs.ics.dao;

import com.fasterxml.jackson.databind.util.JSONPObject;
import com.zaxxer.hikari.HikariDataSource;
import org.springframework.jdbc.core.JdbcOperations;
import org.springframework.jdbc.core.JdbcTemplate;
import sk.upjs.ics.entity.Achievement;
import sk.upjs.ics.exception.BadRequestException;

import javax.sql.DataSource;
import java.util.List;


public class PostgresAchievementDao implements AchievementDao {
    private JdbcOperations jdbcOperations;

    public PostgresAchievementDao(JdbcOperations jdbcOperations) {
        this.jdbcOperations = jdbcOperations;
    }

    public Achievement create(Achievement achievement){
        if (achievement == null) {
            throw new BadRequestException("User cannot be null");
        }

        if (achievement.id() != null && !achievement.id().equals(0L)) {
            throw new BadRequestException("Created achievement cannot have id");
        }

        var sql = """
                INSERT INTO achievement 
                (user_id, name, description, date_achieved) 
                VALUES 
                (?, ?, ?, ?) 
                RETURNING *;
                """;

    }

    public Achievement findById(Long id){

    }

    public List<Achievement> findByUserId(Long userId){

    }

    public List<Achievement> findAll(){

    }

    public Achievement update(Achievement achievement){

    }

    public Achievement delete(Achievement achievement){

    }
}
