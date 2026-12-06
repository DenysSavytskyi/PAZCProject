package sk.upjs.ics.service;

import sk.upjs.ics.dao.DaoFactory;
import sk.upjs.ics.dao.UserDao;
import sk.upjs.ics.entity.User;
import sk.upjs.ics.exception.BadRequestException;
import sk.upjs.ics.exception.NotFoundException;
import sk.upjs.ics.session.Session;

import java.time.OffsetDateTime;
import java.util.regex.Pattern;

/** Registration and login. Error messages carry i18n keys (messageKey) for the login window. */
public class AuthService {

    private static final Pattern USERNAME = Pattern.compile("[A-Za-z0-9_]{3,30}");
    private static final int MIN_PASSWORD_LENGTH = 6;

    private final UserDao userDao;

    public AuthService(UserDao userDao) {
        this.userDao = userDao;
    }

    public static AuthService create() {
        return new AuthService(DaoFactory.INSTANCE.getUserDao());
    }

    public User register(String username, String password, String confirmPassword) {
        String name = username == null ? "" : username.strip();
        if (name.isEmpty() || password == null || password.isEmpty()) {
            throw new BadRequestException("Fill in all fields", "login.error.empty");
        }
        if (!USERNAME.matcher(name).matches()) {
            throw new BadRequestException("Invalid username", "login.error.usernameFormat");
        }
        if (password.length() < MIN_PASSWORD_LENGTH) {
            throw new BadRequestException("Password too short", "login.error.passwordShort");
        }
        if (!password.equals(confirmPassword)) {
            throw new BadRequestException("Passwords differ", "login.error.passwordMismatch");
        }
        User candidate = new User(null, null, null, name, PasswordHasher.hash(password), 0, OffsetDateTime.now(), false);
        EntityValidator.validate(candidate);
        User created = userDao.create(candidate);          // duplicate username -> BadRequestException(login.error.exists)
        Session.set(created);
        return created;
    }

    public User login(String username, String password) {
        String name = username == null ? "" : username.strip();
        if (name.isEmpty() || password == null || password.isEmpty()) {
            throw new BadRequestException("Fill in all fields", "login.error.empty");
        }
        User user;
        try {
            user = userDao.findByUsername(name);
        } catch (NotFoundException e) {
            throw invalid();
        }
        if (!PasswordHasher.verify(password, user.passwordHash())) {
            throw invalid();                               // same message for "no such user" and "wrong password"
        }
        Session.set(user);
        return user;
    }

    private static BadRequestException invalid() {
        return new BadRequestException("Invalid username or password", "login.error.invalid");
    }
}
