package sk.upjs.ics.config;

import java.util.Locale;

public enum Language {

    EN("en", "English"),
    SK("sk", "Slovenčina"),
    UK("uk", "Українська");

    private final String code;
    private final String name;

    Language(String code, String name) {
        this.code = code;
        this.name = name;
    }

    public Locale locale() {
        return Locale.forLanguageTag(code);
    }

    @Override
    public String toString() {
        return name;
    }

    public static Language fromSystem() {
        String systemLanguage = Locale.getDefault().getLanguage();

        for (Language language : values()) {
            if (language.code.equals(systemLanguage)) {
                return language;
            }
        }

        return EN;
    }
}