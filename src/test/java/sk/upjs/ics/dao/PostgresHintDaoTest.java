package sk.upjs.ics.dao;

import com.zaxxer.hikari.HikariDataSource;
import org.junit.jupiter.api.BeforeEach;
import org.springframework.jdbc.core.JdbcTemplate;
import sk.upjs.ics.TestFactory;
import sk.upjs.ics.entity.Hint;

import java.util.List;

class PostgresHintDaoTest {

    private PostgresHintDao hintDao;

    @BeforeEach
    void setUp() {
        var postgres = TestFactory.INSTANCE.getPostgres();
        HikariDataSource dataSource = new HikariDataSource();
        dataSource.setJdbcUrl(postgres.getJdbcUrl());
        dataSource.setUsername(postgres.getUsername());
        dataSource.setPassword(postgres.getPassword());
        JdbcTemplate jdbcTemplate = new JdbcTemplate(dataSource);
        hintDao = new PostgresHintDao(jdbcTemplate);
    }

    Hint createHint() {
        Hint hint = new Hint(null, 1L, "Hint Text", 10);
        return hintDao.create(hint);
    }

    Hint findHintById(Long id) {
        return hintDao.findById(id);
    }
}
