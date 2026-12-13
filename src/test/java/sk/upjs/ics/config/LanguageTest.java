package sk.upjs.ics.config;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

import java.util.Locale;

import static org.junit.jupiter.api.Assertions.*;

class LanguageTest {

    private final Locale original = Locale.getDefault();

    @AfterEach
    void restoreLocale() {
        Locale.setDefault(original);
    }

    @Test
    void theSystemLanguageIsUsedWhenItIsSupported() {
        Locale.setDefault(Locale.forLanguageTag("sk-SK"));
        assertEquals(Language.SK, Language.fromSystem());
        Locale.setDefault(Locale.forLanguageTag("uk-UA"));
        assertEquals(Language.UK, Language.fromSystem());
        Locale.setDefault(Locale.ENGLISH);
        assertEquals(Language.EN, Language.fromSystem());
    }

    @Test
    void anUnsupportedSystemLanguageFallsBackToEnglish() {
        Locale.setDefault(Locale.GERMANY);
        assertEquals(Language.EN, Language.fromSystem());
        Locale.setDefault(Locale.JAPAN);
        assertEquals(Language.EN, Language.fromSystem());
    }

    @Test
    void everyLanguageHasALocaleAndAReadableName() {
        assertEquals("sk", Language.SK.locale().getLanguage());
        assertEquals("uk", Language.UK.locale().getLanguage());
        assertEquals("en", Language.EN.locale().getLanguage());
        assertEquals("Slovenčina", Language.SK.toString());
        assertEquals("Українська", Language.UK.toString());
        assertEquals("English", Language.EN.toString());
        assertEquals(3, Language.values().length);
    }
}
