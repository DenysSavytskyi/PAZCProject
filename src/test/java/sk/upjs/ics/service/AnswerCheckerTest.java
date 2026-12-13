package sk.upjs.ics.service;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class AnswerCheckerTest {

    @Test
    void ignoresCaseAndWhitespace() {
        assertTrue(AnswerChecker.matches("HELLO WORLD", "hello world"));
        assertTrue(AnswerChecker.matches("HELLO WORLD", "  Hello   World \n"));
        assertTrue(AnswerChecker.matches("HELLO WORLD", "HELLOWORLD"));
    }

    @Test
    void differentTextIsWrong() {
        assertFalse(AnswerChecker.matches("HELLO WORLD", "HELLO WORLDS"));
        assertFalse(AnswerChecker.matches("HELLO", ""));
    }

    @Test
    void nullIsAlwaysWrong() {
        assertFalse(AnswerChecker.matches(null, "x"));
        assertFalse(AnswerChecker.matches("x", null));
        assertFalse(AnswerChecker.matches(null, null));
    }

    @Test
    void caseSensitiveAnswersLikeRc4StillMatchIgnoringCase() {
        assertTrue(AnswerChecker.matches("Plaintext", "PLAINTEXT"));
    }
}
