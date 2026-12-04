package sk.upjs.ics.session;

import sk.upjs.ics.dao.DaoFactory;
import sk.upjs.ics.entity.User;

public final class Session {

    private static User current;

    private Session() {
    }

    public static User current() {
        if (current == null) {
            throw new IllegalStateException("No user is signed in");
        }
        return current;
    }

    public static void set(User user) {
        if (user == null) {
            throw new IllegalArgumentException("User cannot be null");
        }
        current = user;
    }

    public static void clear() {
        current = null;
    }

    public static boolean isAdmin() {
        return current != null && Boolean.TRUE.equals(current.isAdmin());
    }

    public static void requireAdmin() {
        if (!isAdmin()) {
            throw new SecurityException("Administrator access is required");
        }
    }

    public static void refresh() {
        if (current != null) {
            current = DaoFactory.INSTANCE.getUserDao().findById(current.id());
        }
    }
}
