package sk.upjs.ics.service;

import sk.upjs.ics.dao.UserDao;
import sk.upjs.ics.entity.User;
import sk.upjs.ics.exception.BadRequestException;
import sk.upjs.ics.exception.NotFoundException;
import sk.upjs.ics.session.Session;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.Map;
import java.util.regex.Pattern;

public final class AuthService {

    private static final Pattern USERNAME_PATTERN = Pattern.compile("[A-Za-z0-9_]{3,30}");

    private final UserDao userDao;

    public AuthService(UserDao userDao) {
        this.userDao = userDao;
    }

    public User register(String username, String password, String confirm) {
        if (username == null || password == null || confirm == null
                || username.isBlank() || password.isBlank() || confirm.isBlank()) {
            throw new BadRequestException("Registration fields cannot be empty", "login.error.empty");
        }
        if (!USERNAME_PATTERN.matcher(username).matches()) {
            throw new BadRequestException("Username must contain 3-30 letters, digits, or underscores",
                    "login.error.usernameFormat");
        }
        if (password.length() < 6) {
            throw new BadRequestException("Password must contain at least 6 characters", "login.error.passwordShort");
        }
        if (!password.equals(confirm)) {
            throw new BadRequestException("Passwords do not match", "login.error.passwordMismatch");
        }

        User user = new User(null, Map.of(), List.of(), username, PasswordHasher.hash(password),
                0, OffsetDateTime.now(), false);
        EntityValidator.validate(user);
        User created = userDao.create(user);
        Session.set(created);
        return created;
    }

    public User login(String username, String password) {
        if (username == null || password == null || username.isBlank() || password.isBlank()) {
            throw invalidCredentials();
        }

        User user;
        try {
            user = userDao.findByUsername(username);
        } catch (NotFoundException e) {
            throw invalidCredentials();
        }
        if (!PasswordHasher.verify(password, user.passwordHash())) {
            throw invalidCredentials();
        }

        Session.set(user);
        return user;
    }

    private static BadRequestException invalidCredentials() {
        return new BadRequestException("Invalid username or password", "login.error.invalid");
    }
}
