package sk.upjs.ics.service;

import java.util.Locale;

public final class AnswerChecker {

    private AnswerChecker() {
    }

    public static boolean matches(String expected, String actual) {
        if (expected == null || actual == null) {
            return false;
        }

        return normalize(expected).equals(normalize(actual));
    }

    static String normalize(String text) {
        return text.trim().toUpperCase(Locale.ROOT).replaceAll("\\s+", "");
    }
}