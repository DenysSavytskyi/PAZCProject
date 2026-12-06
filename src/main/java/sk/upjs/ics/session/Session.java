package sk.upjs.ics.session;

import sk.upjs.ics.dao.DaoFactory;
import sk.upjs.ics.entity.User;

/**
 * The logged-in user. IMPORTANT: User is an immutable SNAPSHOT. After anything changes in the DB
 * (attempt started, challenge solved, achievement changed) call refresh() to get a new snapshot.
 */
public final class Session {

    private static User current;

    private Session() {
    }

    public static User current() {
        if (current == null) {
            throw new IllegalStateException("Nobody is logged in");
        }
        return current;
    }

    public static boolean isLoggedIn() {
        return current != null;
    }

    public static void set(User user) {
        current = user;
    }

    public static void clear() {
        current = null;
    }

    public static boolean isAdmin() {
        return current != null && Boolean.TRUE.equals(current.isAdmin());
    }

    /** @throws IllegalStateException when the current user is not an administrator */
    public static void requireAdmin() {
        if (!isAdmin()) {
            throw new IllegalStateException("Administrator rights are required");
        }
    }

    /** Re-reads the user (score, attempts, achievements) from the database. */
    public static User refresh() {
        current = DaoFactory.INSTANCE.getUserDao().findById(current().id());
        return current;
    }
}
