package sk.upjs.ics.config;

import java.text.MessageFormat;
import java.util.MissingResourceException;
import java.util.ResourceBundle;

public final class I18n {

    private static Language language = Language.fromSystem();

    private I18n() {
    }

    public static Language language() {
        return language;
    }

    public static void setLanguage(Language newLanguage) {
        if (newLanguage == null) {
            throw new IllegalArgumentException("Language cannot be null");
        }
        language = newLanguage;
    }

    public static ResourceBundle bundle() {
        return ResourceBundle.getBundle("i18n.messages", language.locale());
    }

    public static String get(String key) {
        try {
            return bundle().getString(key);
        } catch (MissingResourceException e) {
            return "!" + key + "!";
        }
    }

    public static String get(String key, Object... args) {
        return MessageFormat.format(get(key), args);
    }
}
