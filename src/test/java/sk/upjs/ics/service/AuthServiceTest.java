package sk.upjs.ics.service;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import sk.upjs.ics.dao.UserDao;
import sk.upjs.ics.entity.User;
import sk.upjs.ics.exception.BadRequestException;
import sk.upjs.ics.exception.NotFoundException;
import sk.upjs.ics.session.Session;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class AuthServiceTest {

    private UserDao userDao;
    private AuthService authService;

    @BeforeEach
    void setUp() {
        userDao = mock(UserDao.class);
        authService = new AuthService(userDao);
        Session.clear();
    }

    @AfterEach
    void tearDown() {
        Session.clear();
    }

    @Test
    void loginSetsSessionForValidCredentials() {
        User user = user(12L, "demo", PasswordHasher.hash("demo123"));
        when(userDao.findByUsername("demo")).thenReturn(user);

        assertSame(user, authService.login("demo", "demo123"));
        assertSame(user, Session.current());
    }

    @Test
    void loginDoesNotRevealWhetherUsernameExists() {
        when(userDao.findByUsername("missing")).thenThrow(new NotFoundException("not found"));

        BadRequestException error = assertThrows(
                BadRequestException.class, () -> authService.login("missing", "wrong"));

        assertEquals("login.error.invalid", error.messageKey());
    }

    @Test
    void registerStoresHashedPasswordAndSignsUserIn() {
        when(userDao.create(any(User.class))).thenAnswer(invocation -> {
            User candidate = invocation.getArgument(0);
            return new User(15L, candidate.achievements(), candidate.attempts(), candidate.username(),
                    candidate.passwordHash(), candidate.totalScore(), candidate.createdAt(), candidate.isAdmin());
        });

        User created = authService.register("new_user", "secret1", "secret1");

        assertEquals(15L, created.id());
        assertTrue(PasswordHasher.verify("secret1", created.passwordHash()));
        assertSame(created, Session.current());
    }

    @Test
    void registerRejectsPasswordsThatDoNotMatch() {
        BadRequestException error = assertThrows(
                BadRequestException.class,
                () -> authService.register("new_user", "secret1", "different"));

        assertEquals("login.error.passwordMismatch", error.messageKey());
    }

    private static User user(Long id, String username, String passwordHash) {
        return new User(id, Map.of(), List.of(), username, passwordHash,
                0, OffsetDateTime.now(), false);
    }
}
