package sk.upjs.ics.config;

import java.text.MessageFormat;
import java.util.MissingResourceException;
import java.util.ResourceBundle;

/**
 * Texts of the user interface. The language starts as the system language (requirement of the course)
 * and can be changed at any time without restarting; the change is NOT stored.
 * FXML files load texts through the bundle ("%nav.algorithms"), Java code uses get(...).
 */
public final class I18n {

    private static final String BASE_NAME = "i18n.messages";
    private static Language language = Language.fromSystem();

    private I18n() {
    }

    public static Language language() {
        return language;
    }

    public static void setLanguage(Language newLanguage) {
        language = newLanguage;
    }

    /** Bundle for FXMLLoader. There is no root messages.properties, so always pass a Locale of the enum. */
    public static ResourceBundle bundle() {
        return ResourceBundle.getBundle(BASE_NAME, language.locale());
    }

    public static String get(String key) {
        try {
            return bundle().getString(key);
        } catch (MissingResourceException e) {
            return "!" + key + "!";                         // a visible marker instead of a crash
        }
    }

    /** Texts with {0}, {1} ... placeholders (java.text.MessageFormat; do not use apostrophes in such texts). */
    public static String get(String key, Object... args) {
        return new MessageFormat(get(key), language.locale()).format(args);
    }
}
