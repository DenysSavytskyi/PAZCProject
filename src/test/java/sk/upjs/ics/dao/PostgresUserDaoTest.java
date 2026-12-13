package sk.upjs.ics.dao;

import org.junit.jupiter.api.Test;
import sk.upjs.ics.entity.Achievement;
import sk.upjs.ics.entity.AlgorithmType;
import sk.upjs.ics.entity.Challenge;
import sk.upjs.ics.entity.User;
import sk.upjs.ics.exception.BadRequestException;
import sk.upjs.ics.exception.NotFoundException;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class PostgresUserDaoTest extends AbstractDaoTest {

    private static User candidate(String username) {
        return new User(null, Map.of(), List.of(), username, "salt:hash", 0, OffsetDateTime.now(), false);
    }

    @Test
    void createReturnsUserWithIdAndEmptyCollections() {
        User created = userDao.create(candidate("alice"));
        assertNotNull(created.id());
        assertEquals("alice", created.username());
        assertEquals(0, created.totalScore());
        assertFalse(created.isAdmin());
        assertTrue(created.achievements().isEmpty());
        assertTrue(created.attempts().isEmpty());
    }

    @Test
    void createRejectsNullEntityWithIdAndDuplicateUsername() {
        assertThrows(BadRequestException.class, () -> userDao.create(null));
        assertThrows(BadRequestException.class, () -> userDao.create(new User(5L, Map.of(), List.of(), "x", "h", 0, OffsetDateTime.now(), false)));
        userDao.create(candidate("alice"));
        BadRequestException e = assertThrows(BadRequestException.class, () -> userDao.create(candidate("alice")));
        assertEquals("login.error.exists", e.messageKey());
    }

    @Test
    void findByIdAndFindByUsername() {
        User alice = newUser("alice");
        assertEquals(alice.id(), userDao.findById(alice.id()).id());
        assertEquals(alice.id(), userDao.findByUsername("alice").id());
        assertThrows(BadRequestException.class, () -> userDao.findById(null));
        assertThrows(NotFoundException.class, () -> userDao.findById(999L));
        assertThrows(NotFoundException.class, () -> userDao.findByUsername("nobody"));
    }

    @Test
    void findAllReturnsEveryoneWithTheirOwnData() {
        User alice = newUser("alice");
        User bob = newUser("bob");
        Challenge c = newChallenge(newAlgorithm("A", AlgorithmType.STREAM), 1, 10);
        attempt(alice, c, true, 10);
        attempt(alice, c, false, 11);
        attempt(bob, c, false, 12);
        Map<String, User> byName = new java.util.HashMap<>();
        userDao.findAll().forEach(u -> byName.put(u.username(), u));
        assertEquals(2, byName.get("alice").attempts().size());
        assertEquals(1, byName.get("bob").attempts().size());
    }

    @Test
    void findByIdLoadsAttemptsNewestFirstAndAchievementsWithDates() {
        User user = newUser("alice");
        Challenge c = newChallenge(newAlgorithm("A", AlgorithmType.STREAM), 1, 10);
        Long first = attempt(user, c, false, 5);
        Long second = attempt(user, c, true, 6);
        Achievement a1 = newAchievement("First", "{\"type\": \"FIRST_SOLVE\"}");
        Achievement a2 = newAchievement("Second", "{\"type\": \"SOLVE_COUNT\", \"count\": 2}");
        userDao.unlockAchievement(user.id(), a1.id());
        userDao.unlockAchievement(user.id(), a2.id());

        User loaded = userDao.findById(user.id());
        assertEquals(List.of(second, first), loaded.attempts().stream().map(a -> a.id()).toList());
        assertEquals(2, loaded.achievements().size());
        assertTrue(loaded.hasAchievement(a1));
        assertNotNull(loaded.achievements().get(a1));                    // the unlock date
        // 2 attempts x 2 achievements must NOT become 4 rows (Cartesian product)
        assertEquals(2, loaded.attempts().size());
    }

    @Test
    void loadedUserIsImmutable() {
        User user = newUser("alice");
        Achievement a = newAchievement("First", "{\"type\": \"FIRST_SOLVE\"}");
        userDao.unlockAchievement(user.id(), a.id());
        User loaded = userDao.findById(user.id());
        assertThrows(UnsupportedOperationException.class, () -> loaded.achievements().put(a, OffsetDateTime.now()));
        assertThrows(UnsupportedOperationException.class, () -> loaded.attempts().clear());
    }

    @Test
    void unlockAchievementReturnsTrueOnlyTheFirstTime() {
        User user = newUser("alice");
        Achievement a = newAchievement("First", "{\"type\": \"FIRST_SOLVE\"}");
        assertTrue(userDao.unlockAchievement(user.id(), a.id()));
        assertFalse(userDao.unlockAchievement(user.id(), a.id()));       // repeat: nothing inserted
        assertEquals(1, userDao.findById(user.id()).achievements().size());
        assertEquals(1, userDao.findUnlockedAchievementIds(user.id()).size());
        assertTrue(userDao.findUnlockedAchievementIds(user.id()).containsKey(a.id()));
        assertThrows(BadRequestException.class, () -> userDao.unlockAchievement(user.id(), 999L));
        assertThrows(BadRequestException.class, () -> userDao.unlockAchievement(999L, a.id()));
    }

    @Test
    void addScoreAddsAndNeverGoesNegative() {
        User user = newUser("alice");
        userDao.addScore(user.id(), 50);
        userDao.addScore(user.id(), 25);
        assertEquals(75, userDao.findById(user.id()).totalScore());
        assertThrows(BadRequestException.class, () -> userDao.addScore(user.id(), -1000));
        assertEquals(75, userDao.findById(user.id()).totalScore());
        assertThrows(NotFoundException.class, () -> userDao.addScore(999L, 5));
    }

    @Test
    void createRejectsATooLongUsername() {
        BadRequestException e = assertThrows(BadRequestException.class, () -> userDao.create(candidate("u".repeat(31))));
        assertNull(e.messageKey());                           // generic constraint violation, not "username exists"
    }

    @Test
    void createStoresTheAdminFlag() {
        User admin = userDao.create(new User(null, Map.of(), List.of(), "boss", "salt:hash", 0, OffsetDateTime.now(), true));
        assertTrue(admin.isAdmin());
        assertTrue(userDao.findByUsername("boss").isAdmin());
    }

    @Test
    void findUnlockedAchievementIdsOfAUserWithoutAchievementsIsEmpty() {
        assertTrue(userDao.findUnlockedAchievementIds(newUser("alice").id()).isEmpty());
    }

    @Test
    void findAllOnAnEmptyTableIsEmpty() {
        assertTrue(userDao.findAll().isEmpty());
    }

    @Test
    void usersDoNotSeeEachOthersAchievementsAndAttempts() {
        User alice = newUser("alice");
        User bob = newUser("bob");
        Achievement a = newAchievement("First", "{\"type\": \"FIRST_SOLVE\"}");
        Challenge c = newChallenge(newAlgorithm("A", AlgorithmType.STREAM), 1, 10);
        userDao.unlockAchievement(alice.id(), a.id());
        attempt(alice, c, true, 10);
        assertEquals(1, userDao.findById(alice.id()).achievements().size());
        assertEquals(1, userDao.findById(alice.id()).attempts().size());
        assertTrue(userDao.findById(bob.id()).achievements().isEmpty());
        assertTrue(userDao.findById(bob.id()).attempts().isEmpty());
    }
}
