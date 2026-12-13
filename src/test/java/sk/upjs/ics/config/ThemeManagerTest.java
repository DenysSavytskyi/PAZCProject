package sk.upjs.ics.config;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class ThemeManagerTest {

    private ThemeManager.Theme original;

    @BeforeEach
    void remember() {
        original = ThemeManager.current();
    }

    @AfterEach
    void restore() {
        while (ThemeManager.current() != original) {
            ThemeManager.toggle();
        }
    }

    @Test
    void toggleSwitchesBetweenLightAndDark() {
        ThemeManager.Theme before = ThemeManager.current();
        ThemeManager.toggle();
        assertNotEquals(before, ThemeManager.current());
        ThemeManager.toggle();
        assertEquals(before, ThemeManager.current());
    }

    @Test
    void bothThemesAndTheSharedStylesheetExist() {
        assertEquals(2, ThemeManager.Theme.values().length);
        assertNotNull(ThemeManager.class.getResource("/css/base.css"));
        assertNotNull(ThemeManager.class.getResource("/css/light.css"));
        assertNotNull(ThemeManager.class.getResource("/css/dark.css"));
    }
}
