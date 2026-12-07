package sk.upjs.ics.config;

import java.io.FileInputStream;
import java.io.IOException;
import java.util.Properties;

public final class AppConfig {

    private static final Properties PROPERTIES = new Properties();

    private AppConfig() {
    }

    /**
     * Loads properties from the specified file.
     * @param filePath Path to the properties file.
     * @throws IOException If the file cannot be read.
     */
    public static void load(String filePath) throws IOException {
        try (FileInputStream input = new FileInputStream(filePath)) {
            PROPERTIES.load(input);
        }
    }

    public static String jdbcUrl() {
        return PROPERTIES.getProperty("db.url", "jdbc:postgresql://localhost:5433/cryptoedu");
    }

    public static String dbUser() {
        return PROPERTIES.getProperty("db.user", "cryptoedu");
    }

    public static String dbPassword() {
        return PROPERTIES.getProperty("db.password", "cryptoedu");
    }

    public static int poolSize() {
        return Integer.parseInt(PROPERTIES.getProperty("db.pool.size", "5"));
    }

    public static String get(String key, String defaultValue) {
        return PROPERTIES.getProperty(key, defaultValue);
    }
}
