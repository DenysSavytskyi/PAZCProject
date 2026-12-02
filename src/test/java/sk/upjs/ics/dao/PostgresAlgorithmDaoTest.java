package sk.upjs.ics.dao;

import com.zaxxer.hikari.HikariDataSource;
import org.junit.jupiter.api.BeforeEach;
import org.springframework.jdbc.core.JdbcTemplate;
import sk.upjs.ics.TestFactory;
import sk.upjs.ics.entity.Algorithm;
import sk.upjs.ics.entity.AlgorithmType;

class PostgresAlgorithmDaoTest {

    private PostgresAlgorithmDao algorithmDao;

    @BeforeEach
    void setUp() {
        var postgres = TestFactory.INSTANCE.getPostgres();
        HikariDataSource dataSource = new HikariDataSource();
        dataSource.setJdbcUrl(postgres.getJdbcUrl());
        dataSource.setUsername(postgres.getUsername());
        dataSource.setPassword(postgres.getPassword());
        JdbcTemplate jdbcTemplate = new JdbcTemplate(dataSource);
        algorithmDao = new PostgresAlgorithmDao(jdbcTemplate);
    }

    Algorithm createAlgorithm() {
        Algorithm algorithm = new Algorithm(null, "Caesar", AlgorithmType.SUBSTITUTION);
        return algorithmDao.create(algorithm);
    }

    Algorithm findAlgorithmById(Long id) {
        return algorithmDao.findById(id);
    }
}
