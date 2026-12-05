package sk.upjs.ics.config;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.Map;
import java.util.Properties;

/**
 * Application configuration. Lookup order (first non-blank value wins):
 *
 *   environment variables of the OS (DB_HOST, DB_PORT, DB_NAME, DB_USER, DB_PASSWORD, DB_URL, DB_POOL_SIZE)
 *   file {@code .envlocal} in the working directory (local database, not in git)
 *   file {@code .env} in the working directory (shared team database, not in git)
 *   {@code /application.properties} from the classpath (keys db.host, db.port, ...)
 *   built-in default - it must match the defaults in docker-compose.yaml, so that
 *       "docker compose up -d" + "mvn clean javafx:run" work on a clean machine without any file.
 *
 */
public final class AppConfig {

    private static final Map<String, String> ENV_LOCAL = readEnvFile(Path.of(".envlocal"));
    private static final Map<String, String> ENV = readEnvFile(Path.of(".env"));
    private static final Properties PROPERTIES = readProperties();

    private AppConfig() {
    }

    /** DB_URL if set, otherwise jdbc:postgresql://DB_HOST:DB_PORT/DB_NAME. */
    public static String jdbcUrl() {
        String explicit = get("DB_URL", null);
        if (explicit != null) {
            return explicit;
        }
        return "jdbc:postgresql://" + get("DB_HOST", "localhost") + ":" + get("DB_PORT", "5433")
                + "/" + get("DB_NAME", "cryptoedu");
    }

    public static String dbUser() {
        return get("DB_USER", "cryptoedu");
    }

    public static String dbPassword() {
        return get("DB_PASSWORD", "cryptoedu");
    }

    public static int poolSize() {
        try {
            return Integer.parseInt(get("DB_POOL_SIZE", "5"));
        } catch (NumberFormatException e) {
            return 5;
        }
    }

    static String get(String key, String defaultValue) {
        String value = blankToNull(System.getenv(key));
        if (value == null) {
            value = blankToNull(ENV_LOCAL.get(key));
        }
        if (value == null) {
            value = blankToNull(ENV.get(key));
        }
        if (value == null) {
            // DB_POOL_SIZE -> db.pool.size
            value = blankToNull(PROPERTIES.getProperty(key.toLowerCase().replace('_', '.')));
        }
        return value != null ? value : defaultValue;
    }

    /** Parses lines KEY=VALUE; ignores empty lines, # comments and an optional "export " prefix. */
    static Map<String, String> parseEnv(Iterable<String> lines) {
        Map<String, String> result = new HashMap<>();
        for (String raw : lines) {
            String line = raw.strip();
            if (line.isEmpty() || line.startsWith("#")) {
                continue;
            }
            if (line.startsWith("export ")) {
                line = line.substring("export ".length()).strip();
            }
            int eq = line.indexOf('=');
            if (eq <= 0) {
                continue;
            }
            String key = line.substring(0, eq).strip();
            String value = line.substring(eq + 1).strip();
            if (value.length() >= 2
                    && (value.startsWith("\"") && value.endsWith("\"") || value.startsWith("'") && value.endsWith("'"))) {
                value = value.substring(1, value.length() - 1);
            }
            result.put(key, value);
        }
        return result;
    }

    private static Map<String, String> readEnvFile(Path path) {
        if (!Files.isRegularFile(path)) {
            return Map.of();
        }
        try {
            return parseEnv(Files.readAllLines(path, StandardCharsets.UTF_8));
        } catch (IOException e) {
            return Map.of();
        }
    }

    private static Properties readProperties() {
        Properties properties = new Properties();
        try (InputStream in = AppConfig.class.getResourceAsStream("/application.properties")) {
            if (in != null) {
                properties.load(in);
            }
        } catch (IOException ignored) {
            // defaults are used
        }
        return properties;
    }

    private static String blankToNull(String s) {
        return s == null || s.isBlank() ? null : s.strip();
    }
}
