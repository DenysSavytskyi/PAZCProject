package sk.upjs.ics.config;

import javafx.scene.Scene;
import javafx.scene.control.DialogPane;

import java.util.prefs.Preferences;

public final class ThemeManager {

    public enum Theme {
        LIGHT,
        DARK
    }

    private static final Preferences PREFERENCES = Preferences.userNodeForPackage(ThemeManager.class);
    private static Theme theme = Theme.valueOf(PREFERENCES.get("theme", Theme.LIGHT.name()));

    private ThemeManager() {
    }

    public static Theme theme() {
        return theme;
    }

    public static void toggle() {
        theme = theme == Theme.LIGHT ? Theme.DARK : Theme.LIGHT;
        PREFERENCES.put("theme", theme.name());
    }

    public static void apply(Scene scene) {
        scene.getStylesheets().setAll(
                ThemeManager.class.getResource("/css/base.css").toExternalForm(),
                stylesheet(theme).toExternalForm());
    }

    public static void style(DialogPane dialogPane) {
        dialogPane.getStylesheets().setAll(
                ThemeManager.class.getResource("/css/base.css").toExternalForm(),
                stylesheet(theme).toExternalForm());
    }

    private static java.net.URL stylesheet(Theme selectedTheme) {
        String path = selectedTheme == Theme.LIGHT ? "/css/light.css" : "/css/dark.css";
        return ThemeManager.class.getResource(path);
    }
}
