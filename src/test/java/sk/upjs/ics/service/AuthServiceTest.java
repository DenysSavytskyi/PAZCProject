package sk.upjs.ics.service;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import sk.upjs.ics.dao.AbstractDaoTest;
import sk.upjs.ics.entity.User;
import sk.upjs.ics.exception.BadRequestException;
import sk.upjs.ics.session.Session;

import static org.junit.jupiter.api.Assertions.*;

class AuthServiceTest extends AbstractDaoTest {

    private final AuthService auth = new AuthService(userDao);

    @AfterEach
    void logout() {
        Session.clear();
    }

    private String keyOf(Runnable action) {
        return assertThrows(BadRequestException.class, action::run).messageKey();
    }

    @Test
    void registerCreatesAUserWithAHashedPasswordAndLogsHimIn() {
        User user = auth.register("alice_1", "secret123", "secret123");
        assertEquals("alice_1", user.username());
        assertNotEquals("secret123", user.passwordHash());
        assertTrue(PasswordHasher.verify("secret123", user.passwordHash()));
        assertFalse(user.isAdmin());
        assertEquals(user.id(), Session.current().id());
    }

    @Test
    void registerValidatesTheInput() {
        assertEquals("login.error.empty", keyOf(() -> auth.register("", "secret123", "secret123")));
        assertEquals("login.error.empty", keyOf(() -> auth.register("alice", "", "")));
        assertEquals("login.error.usernameFormat", keyOf(() -> auth.register("a b", "secret123", "secret123")));
        assertEquals("login.error.usernameFormat", keyOf(() -> auth.register("ab", "secret123", "secret123")));
        assertEquals("login.error.passwordShort", keyOf(() -> auth.register("alice", "12345", "12345")));
        assertEquals("login.error.passwordMismatch", keyOf(() -> auth.register("alice", "secret123", "secret124")));
    }

    @Test
    void registerRejectsADuplicateUsername() {
        auth.register("alice", "secret123", "secret123");
        assertEquals("login.error.exists", keyOf(() -> auth.register("alice", "other-pass", "other-pass")));
    }

    @Test
    void loginAcceptsTheRightPasswordOnly() {
        auth.register("alice", "secret123", "secret123");
        Session.clear();
        assertEquals("alice", auth.login("alice", "secret123").username());
        assertTrue(Session.isLoggedIn());
        Session.clear();
        assertEquals("login.error.invalid", keyOf(() -> auth.login("alice", "wrong-pass")));
        assertFalse(Session.isLoggedIn());
    }

    @Test
    void loginGivesTheSameAnswerForAnUnknownUser() {
        assertEquals("login.error.invalid", keyOf(() -> auth.login("ghost", "secret123")));
        assertEquals("login.error.empty", keyOf(() -> auth.login(" ", "x")));
    }
}
