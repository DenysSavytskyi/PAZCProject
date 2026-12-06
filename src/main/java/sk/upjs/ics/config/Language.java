package sk.upjs.ics.config;

import java.util.Locale;

/** Languages of the UI. The text files are i18n/messages_{code}.properties. */
public enum Language {
    EN("en", "English"),
    SK("sk", "Slovenčina"),
    UK("uk", "Українська");

    private final String code;
    private final String displayName;

    Language(String code, String displayName) {
        this.code = code;
        this.displayName = displayName;
    }

    public Locale locale() {
        return Locale.forLanguageTag(code);
    }

    /** The system language if the application supports it, otherwise English. */
    public static Language fromSystem() {
        String systemLanguage = Locale.getDefault().getLanguage();
        for (Language language : values()) {
            if (language.code.equals(systemLanguage)) {
                return language;
            }
        }
        return EN;
    }

    /** Shown in the language ComboBox. */
    @Override
    public String toString() {
        return displayName;
    }
}
