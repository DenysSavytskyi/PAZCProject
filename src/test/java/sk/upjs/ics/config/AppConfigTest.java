package sk.upjs.ics.config;

import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

/**
 * The file / environment lookup itself is not tested here.
 */
class AppConfigTest {
    @Test
    void connectionSettingsAreAlwaysAvailable() {
        assertTrue(AppConfig.jdbcUrl().startsWith("jdbc:postgresql://"));
        assertFalse(AppConfig.dbUser().isBlank());
        assertFalse(AppConfig.dbPassword().isBlank());
        assertTrue(AppConfig.poolSize() >= 1);
    }
}
