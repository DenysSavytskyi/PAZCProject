package sk.upjs.ics.dao;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.dao.EmptyResultDataAccessException;
import org.springframework.jdbc.core.JdbcOperations;
import org.springframework.jdbc.core.RowMapper;
import sk.upjs.ics.exception.BadRequestException;
import sk.upjs.ics.exception.NotFoundException;

/**
 * Shared error translation for the DAOs: "no row" -> NotFoundException, violated constraint -> BadRequestException.
 * Without it a missing id surfaces as Spring's EmptyResultDataAccessException and the UI cannot handle it nicely.
 */
final class DaoSupport {

    private DaoSupport() {
    }

    /** Runs a query that must return exactly one row (SELECT ... WHERE id = ?, INSERT/UPDATE/DELETE ... RETURNING). */
    static <T> T one(JdbcOperations jdbcOperations, String sql, RowMapper<T> mapper, Object... args) {
        try {
            return jdbcOperations.queryForObject(sql, mapper, args);
        } catch (EmptyResultDataAccessException e) {
            throw new NotFoundException("Record not found");
        } catch (DataIntegrityViolationException e) {
            boolean delete = sql.stripLeading().toUpperCase().startsWith("DELETE");
            throw new BadRequestException(
                    delete ? "Cannot delete: the record is still used by other data"
                           : "Invalid data: " + e.getMostSpecificCause().getMessage(),
                    delete ? "admin.error.inUse" : null);
        }
    }
}
