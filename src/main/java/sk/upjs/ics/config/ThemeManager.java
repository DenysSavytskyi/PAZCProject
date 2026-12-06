package sk.upjs.ics.config;

import javafx.scene.Scene;
import javafx.scene.control.DialogPane;

import java.util.prefs.Preferences;

/** Light / dark theme: base.css (shared) + light.css or dark.css (colours). The choice is remembered. */
public final class ThemeManager {

    public enum Theme {
        LIGHT("/css/light.css"),
        DARK("/css/dark.css");

        private final String stylesheet;

        Theme(String stylesheet) {
            this.stylesheet = stylesheet;
        }
    }

    private static final String BASE_CSS = "/css/base.css";
    private static final String PREF_KEY = "theme";
    private static final Preferences PREFERENCES = Preferences.userNodeForPackage(ThemeManager.class);

    private static Theme current = load();

    private ThemeManager() {
    }

    public static Theme current() {
        return current;
    }

    public static void toggle() {
        current = current == Theme.LIGHT ? Theme.DARK : Theme.LIGHT;
        try {
            PREFERENCES.put(PREF_KEY, current.name());
        } catch (RuntimeException ignored) {
            // remembering the theme is a nicety, never a reason to fail
        }
    }

    public static void apply(Scene scene) {
        scene.getStylesheets().setAll(url(BASE_CSS), url(current.stylesheet));
    }

    /** Dialogs are separate windows and do not inherit the scene's styles, so every Alert must call this. */
    public static void style(DialogPane pane) {
        pane.getStylesheets().setAll(url(BASE_CSS), url(current.stylesheet));
    }

    private static Theme load() {
        try {
            return Theme.valueOf(PREFERENCES.get(PREF_KEY, Theme.LIGHT.name()));
        } catch (RuntimeException e) {
            return Theme.LIGHT;
        }
    }

    private static String url(String resource) {
        return ThemeManager.class.getResource(resource).toExternalForm();
    }
}
