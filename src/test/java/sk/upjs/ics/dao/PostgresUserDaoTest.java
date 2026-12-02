package sk.upjs.ics.dao;

import com.zaxxer.hikari.HikariDataSource;
import org.junit.jupiter.api.BeforeEach;
import org.springframework.jdbc.core.JdbcTemplate;
import sk.upjs.ics.TestFactory;
import sk.upjs.ics.entity.User;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.Map;

class PostgresUserDaoTest {

    private PostgresUserDao userDao;

    @BeforeEach
    void setUp() {
        var postgres = TestFactory.INSTANCE.getPostgres();
        HikariDataSource dataSource = new HikariDataSource();
        dataSource.setJdbcUrl(postgres.getJdbcUrl());
        dataSource.setUsername(postgres.getUsername());
        dataSource.setPassword(postgres.getPassword());
        JdbcTemplate jdbcTemplate = new JdbcTemplate(dataSource);
        userDao = new PostgresUserDao(jdbcTemplate);
    }

    User createUser() {
        User user = new User(null, Map.of(), List.of(), "testuser", "hashedpassword", 0, OffsetDateTime.now(), false);
        return userDao.create(user);
    }

    User findUserById(Long id) {
        return userDao.findById(id);
    }
}
