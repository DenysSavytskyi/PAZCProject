package sk.upjs.ics.service;

import java.util.Locale;

/** Compares the user's answer with the expected plaintext: case and whitespace are ignored. */
public final class AnswerChecker {

    private AnswerChecker() {
    }

    public static boolean matches(String expected, String actual) {
        if (expected == null || actual == null) {
            return false;
        }
        return normalize(expected).equals(normalize(actual));
    }

    static String normalize(String s) {
        return s.trim().toUpperCase(Locale.ROOT).replaceAll("\\s+", "");
    }
}
