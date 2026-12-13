package sk.upjs.ics.service;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class PasswordHasherTest {

    @Test
    void hashIsNotThePasswordAndFitsTheColumn() {
        String hash = PasswordHasher.hash("secret123");
        assertNotEquals("secret123", hash);
        assertTrue(hash.length() <= 128, "password_hash is VARCHAR(128), was " + hash.length());
        assertEquals(2, hash.split(":").length);
    }

    @Test
    void verifyAcceptsTheRightAndRejectsAWrongPassword() {
        String hash = PasswordHasher.hash("secret123");
        assertTrue(PasswordHasher.verify("secret123", hash));
        assertFalse(PasswordHasher.verify("Secret123", hash));
        assertFalse(PasswordHasher.verify("", hash));
    }

    @Test
    void sameePasswordGivesDifferentHashesBecauseOfTheSalt() {
        assertNotEquals(PasswordHasher.hash("secret123"), PasswordHasher.hash("secret123"));
    }

    @Test
    void verifyNeverThrowsOnBrokenInput() {
        assertFalse(PasswordHasher.verify("x", null));
        assertFalse(PasswordHasher.verify(null, "aa:bb"));
        assertFalse(PasswordHasher.verify("x", "not-a-hash"));
        assertFalse(PasswordHasher.verify("x", "zz:yy"));
    }

    @Test
    void blankPasswordCannotBeHashed() {
        assertThrows(IllegalArgumentException.class, () -> PasswordHasher.hash(" "));
        assertThrows(IllegalArgumentException.class, () -> PasswordHasher.hash(null));
    }
}
