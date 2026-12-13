package sk.upjs.ics.session;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import sk.upjs.ics.entity.User;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class SessionTest {

    private static User user(boolean admin) {
        return new User(7L, Map.of(), List.of(), "someone", "salt:hash", 0, OffsetDateTime.now(), admin);
    }

    @AfterEach
    void logout() {
        Session.clear();
    }

    @Test
    void nobodyIsLoggedInAtTheStart() {
        assertFalse(Session.isLoggedIn());
        assertFalse(Session.isAdmin());
        assertThrows(IllegalStateException.class, Session::current);
        assertThrows(IllegalStateException.class, Session::requireAdmin);
    }

    @Test
    void aRegularUserIsLoggedInButNotAnAdmin() {
        User u = user(false);
        Session.set(u);
        assertTrue(Session.isLoggedIn());
        assertSame(u, Session.current());
        assertFalse(Session.isAdmin());
        assertThrows(IllegalStateException.class, Session::requireAdmin);
    }

    @Test
    void anAdministratorPassesTheAdminCheck() {
        Session.set(user(true));
        assertTrue(Session.isAdmin());
        assertDoesNotThrow(Session::requireAdmin);
    }

    @Test
    void clearLogsTheUserOut() {
        Session.set(user(true));
        Session.clear();
        assertFalse(Session.isLoggedIn());
        assertFalse(Session.isAdmin());
    }
}
