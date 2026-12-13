package sk.upjs.ics.config;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Properties;
import java.util.Set;
import java.util.TreeSet;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Guards the "all texts are translated" requirement: the three language files must have the same keys,
 * and every key used by an FXML file or by Java code must exist.
 */
class I18nTest {

    private static final List<String> LANGUAGES = List.of("en", "sk", "uk");
    private static final List<String> FXML = List.of("navbar", "prefs_bar", "login", "algorithms", "lesson", "challenges",
            "challenge", "attempts", "achievements", "admin");

    private Language original;

    @BeforeEach
    void remember() {
        original = I18n.language();
    }

    @AfterEach
    void restore() {
        I18n.setLanguage(original);
    }

    private static Properties load(String language) throws IOException {
        Properties p = new Properties();
        try (InputStream in = I18nTest.class.getResourceAsStream("/i18n/messages_" + language + ".properties")) {
            assertNotNull(in, "missing file messages_" + language + ".properties");
            p.load(new InputStreamReader(in, StandardCharsets.UTF_8));
        }
        return p;
    }

    private static Set<String> keysOf(String language) throws IOException {
        return new TreeSet<>(load(language).stringPropertyNames());
    }

    @Test
    void allLanguagesHaveExactlyTheSameKeys() throws IOException {
        Set<String> english = keysOf("en");
        assertFalse(english.isEmpty());
        for (String language : List.of("sk", "uk")) {
            Set<String> missing = new TreeSet<>(english);
            missing.removeAll(keysOf(language));
            Set<String> extra = new TreeSet<>(keysOf(language));
            extra.removeAll(english);
            assertTrue(missing.isEmpty(), language + " lacks keys " + missing);
            assertTrue(extra.isEmpty(), language + " has unknown keys " + extra);
        }
    }

    @Test
    void noTextIsEmpty() throws IOException {
        for (String language : LANGUAGES) {
            Properties p = load(language);
            for (String key : p.stringPropertyNames()) {
                assertFalse(p.getProperty(key).isBlank(), language + ": empty text for " + key);
            }
        }
    }

    @Test
    void translationsKeepTheSamePlaceholders() throws IOException {
        Properties english = load("en");
        Pattern placeholder = Pattern.compile("\\{(\\d+)}");
        for (String language : List.of("sk", "uk")) {
            Properties other = load(language);
            for (String key : english.stringPropertyNames()) {
                assertEquals(placeholdersOf(english.getProperty(key), placeholder), placeholdersOf(other.getProperty(key), placeholder),
                        language + ": placeholders of " + key + " differ from English");
            }
        }
    }

    private static Set<String> placeholdersOf(String text, Pattern pattern) {
        Set<String> result = new TreeSet<>();
        Matcher m = pattern.matcher(text);
        while (m.find()) {
            result.add(m.group(1));
        }
        return result;
    }

    @Test
    void textsWithPlaceholdersContainNoApostropheBecauseMessageFormatWouldEatIt() throws IOException {
        Pattern placeholder = Pattern.compile("\\{\\d+}");
        for (String language : LANGUAGES) {
            Properties p = load(language);
            for (String key : p.stringPropertyNames()) {
                if (placeholder.matcher(p.getProperty(key)).find()) {
                    assertFalse(p.getProperty(key).contains("'"), language + ": apostrophe in " + key);
                }
            }
        }
    }

    @Test
    void everyKeyUsedInAnFxmlFileExists() throws IOException {
        Set<String> available = keysOf("en");
        Pattern key = Pattern.compile("\"%([A-Za-z0-9_.]+)\"");
        List<String> missing = new ArrayList<>();
        for (String name : FXML) {
            try (InputStream in = I18nTest.class.getResourceAsStream("/fxml/" + name + ".fxml")) {
                assertNotNull(in, "missing /fxml/" + name + ".fxml");
                Matcher m = key.matcher(new String(in.readAllBytes(), StandardCharsets.UTF_8));
                while (m.find()) {
                    if (!available.contains(m.group(1))) {
                        missing.add(name + ": " + m.group(1));
                    }
                }
            }
        }
        assertTrue(missing.isEmpty(), "keys used in FXML but not defined: " + missing);
    }

    @Test
    void everyFxmlControllerClassExists() throws Exception {
        Pattern controller = Pattern.compile("fx:controller=\"([^\"]+)\"");
        for (String name : FXML) {
            try (InputStream in = I18nTest.class.getResourceAsStream("/fxml/" + name + ".fxml")) {
                Matcher m = controller.matcher(new String(in.readAllBytes(), StandardCharsets.UTF_8));
                assertTrue(m.find(), name + ".fxml has no fx:controller");
                assertNotNull(Class.forName(m.group(1)), name);          // ClassNotFoundException = a window that cannot open
            }
        }
    }

    @Test
    void everyKeyWrittenAsALiteralInJavaCodeExists() throws IOException {
        Path sources = Path.of("src/main/java");
        if (!Files.isDirectory(sources)) {
            return;                                                    // tests started from another folder
        }
        Set<String> available = keysOf("en");
        Pattern call = Pattern.compile("I18n\\.get\\(\\s*\"([^\"]+)\"\\s*[,)]");   // literal keys only, not "type." + name
        Pattern messageKey = Pattern.compile("\"((?:login|admin)\\.error\\.[A-Za-z]+)\"");
        List<String> missing = new ArrayList<>();
        try (Stream<Path> files = Files.walk(sources)) {
            for (Path file : files.filter(f -> f.toString().endsWith(".java")).toList()) {
                String code = Files.readString(file);
                for (Pattern p : List.of(call, messageKey)) {
                    Matcher m = p.matcher(code);
                    while (m.find()) {
                        if (!available.contains(m.group(1))) {
                            missing.add(file.getFileName() + ": " + m.group(1));
                        }
                    }
                }
            }
        }
        assertTrue(missing.isEmpty(), "keys used in Java but not defined: " + missing);
    }

    @Test
    void keysBuiltAtRuntimeExistForEveryEnumValue() throws IOException {
        Set<String> available = keysOf("en");
        for (var type : sk.upjs.ics.entity.AlgorithmType.values()) {
            assertTrue(available.contains("type." + type.name()), "type." + type.name());
            assertTrue(available.contains("type." + type.name() + ".desc"), "type." + type.name() + ".desc");
        }
        for (String key : List.of("sort.name", "sort.type", "attempts.filter.all", "attempts.filter.solved",
                "attempts.filter.unfinished", "filter.all")) {
            assertTrue(available.contains(key), key);
        }
    }

    @Test
    void getReturnsTheTextOfTheCurrentLanguage() {
        I18n.setLanguage(Language.EN);
        assertEquals("Log out", I18n.get("nav.logout"));
        I18n.setLanguage(Language.SK);
        assertEquals("Odhlásiť sa", I18n.get("nav.logout"));
        I18n.setLanguage(Language.UK);
        assertEquals("Вийти", I18n.get("nav.logout"));
        assertEquals(Language.UK, I18n.language());
    }

    @Test
    void aMissingKeyIsShownAsAMarkerInsteadOfCrashing() {
        assertEquals("!no.such.key!", I18n.get("no.such.key"));
    }

    @Test
    void placeholdersAreFilled() {
        I18n.setLanguage(Language.EN);
        assertEquals("Challenge #7 · Caesar Cipher", I18n.get("challenge.title", 7, "Caesar Cipher"));
        I18n.setLanguage(Language.SK);
        assertEquals("Výzva #7 · Caesar Cipher", I18n.get("challenge.title", 7, "Caesar Cipher"));
    }

    @Test
    void theBundleMatchesTheLanguage() {
        I18n.setLanguage(Language.SK);
        assertEquals("sk", I18n.bundle().getLocale().getLanguage());
        I18n.setLanguage(Language.EN);
        assertEquals("en", I18n.bundle().getLocale().getLanguage());
    }
}
