package sk.upjs.ics.service;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import sk.upjs.ics.dao.AbstractDaoTest;
import sk.upjs.ics.entity.Achievement;
import sk.upjs.ics.entity.Algorithm;
import sk.upjs.ics.entity.AlgorithmType;
import sk.upjs.ics.entity.Challenge;
import sk.upjs.ics.entity.Hint;
import sk.upjs.ics.entity.Lesson;
import sk.upjs.ics.entity.User;
import sk.upjs.ics.exception.BadRequestException;
import sk.upjs.ics.exception.NotFoundException;
import sk.upjs.ics.session.Session;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

/** Only an administrator may change algorithms, lessons, challenges, hints and achievements. */
class AdminServiceTest extends AbstractDaoTest {

    private static final String JSON = "{\"type\": \"FIRST_SOLVE\"}";

    private final AdminService admin = new AdminService(algorithmDao, lessonDao, challengeDao, hintDao, achievementDao);

    private static User user(boolean isAdmin) {
        return new User(1L, Map.of(), List.of(), "someone", "salt:hash", 0, OffsetDateTime.now(), isAdmin);
    }

    @BeforeEach
    void loginAsAdmin() {
        Session.set(user(true));
    }

    @AfterEach
    void logout() {
        Session.clear();
    }

    @Test
    void anAdministratorManagesAlgorithms() {
        Algorithm created = admin.createAlgorithm(new Algorithm(null, "Caesar", AlgorithmType.SUBSTITUTION));
        assertNotNull(created.id());
        Algorithm updated = admin.updateAlgorithm(new Algorithm(created.id(), "Caesar 2", AlgorithmType.STREAM));
        assertEquals("Caesar 2", algorithmDao.findById(created.id()).name());
        assertEquals(updated, admin.deleteAlgorithm(updated));
        assertThrows(NotFoundException.class, () -> algorithmDao.findById(created.id()));
    }

    @Test
    void anAdministratorManagesLessons() {
        Algorithm a = newAlgorithm("A", AlgorithmType.STREAM);
        Lesson created = admin.createLesson(new Lesson(null, a.id(), "Intro", "text"));
        admin.updateLesson(new Lesson(created.id(), a.id(), "Intro 2", "new text"));
        assertEquals("Intro 2", lessonDao.findById(created.id()).title());
        admin.deleteLesson(created);
        assertTrue(lessonDao.findByAlgorithmId(a.id()).isEmpty());
    }

    @Test
    void anAdministratorManagesChallengesAndHints() {
        Algorithm a = newAlgorithm("A", AlgorithmType.STREAM);
        Challenge c = admin.createChallenge(new Challenge(null, a.id(), "XYZ", "ABC", 3, 50));
        admin.updateChallenge(new Challenge(c.id(), a.id(), "XYZ", "ABC", 4, 60));
        assertEquals(4, challengeDao.findById(c.id()).difficultyLevel());

        Hint hint = admin.createHint(new Hint(null, c.id(), "first", 5));
        admin.updateHint(new Hint(hint.id(), c.id(), "edited", 7));
        assertEquals("edited", hintDao.findById(hint.id()).hintText());
        admin.deleteHint(hint);
        assertTrue(hintDao.findByChallengeId(c.id()).isEmpty());

        admin.deleteChallenge(c);
        assertTrue(challengeDao.findByAlgorithmId(a.id()).isEmpty());
    }

    @Test
    void anAdministratorManagesAchievementsAndTheirCriteria() {
        Achievement created = admin.createAchievement(new Achievement(null, "First", "d", JSON));
        assertNotNull(created.id());
        admin.updateAchievement(new Achievement(created.id(), "First 2", "d", "{\"type\": \"SOLVE_COUNT\", \"count\": 2}"));
        assertEquals("First 2", achievementDao.findById(created.id()).name());
        admin.deleteAchievement(created);
        assertTrue(achievementDao.findAll().isEmpty());
    }

    @Test
    void anAchievementWithAnUnknownOrBrokenCriterionIsRejected() {
        BadRequestException unknown = assertThrows(BadRequestException.class,
                () -> admin.createAchievement(new Achievement(null, "Bad", "d", "{\"type\": \"NOPE\"}")));
        assertEquals("admin.error.criteria", unknown.messageKey());
        assertThrows(BadRequestException.class, () -> admin.createAchievement(new Achievement(null, "Bad", "d", "not json")));
        Achievement ok = admin.createAchievement(new Achievement(null, "Ok", "d", JSON));
        assertThrows(BadRequestException.class,
                () -> admin.updateAchievement(new Achievement(ok.id(), "Ok", "d", "{\"type\": \"SOLVE_COUNT\"}")));
        assertTrue(achievementDao.findById(ok.id()).criteria().contains("FIRST_SOLVE"));       // nothing was saved
    }

    @Test
    void deletingAnAlgorithmThatIsInUseIsRejectedWithATranslatableKey() {
        Algorithm a = newAlgorithm("Used", AlgorithmType.STREAM);
        newChallenge(a, 1, 10);
        assertEquals("admin.error.inUse", assertThrows(BadRequestException.class, () -> admin.deleteAlgorithm(a)).messageKey());
    }

    @Test
    void aRegularUserCannotChangeAnything() {
        Algorithm a = newAlgorithm("A", AlgorithmType.STREAM);
        Challenge c = newChallenge(a, 1, 10);
        Session.set(user(false));
        Algorithm newAlgorithm = new Algorithm(null, "X", AlgorithmType.STREAM);
        Lesson newLesson = new Lesson(null, a.id(), "T", "x");
        Challenge newChallenge = new Challenge(null, a.id(), "c", "p", 1, 1);
        Hint newHint = new Hint(null, c.id(), "h", 1);
        Achievement newAchievement = new Achievement(null, "A", "d", JSON);
        List<org.junit.jupiter.api.function.Executable> forbidden = List.of(
                () -> admin.createAlgorithm(newAlgorithm), () -> admin.updateAlgorithm(a), () -> admin.deleteAlgorithm(a),
                () -> admin.createLesson(newLesson), () -> admin.updateLesson(newLesson), () -> admin.deleteLesson(newLesson),
                () -> admin.createChallenge(newChallenge), () -> admin.updateChallenge(c), () -> admin.deleteChallenge(c),
                () -> admin.createHint(newHint), () -> admin.updateHint(newHint), () -> admin.deleteHint(newHint),
                () -> admin.createAchievement(newAchievement), () -> admin.updateAchievement(newAchievement),
                () -> admin.deleteAchievement(newAchievement));
        for (var action : forbidden) {
            assertThrows(IllegalStateException.class, action);
        }
        assertEquals(1, algorithmDao.findAll().size());                // nothing was touched
        assertEquals(1, challengeDao.findAll().size());
    }

    @Test
    void nobodyLoggedInCannotChangeAnything() {
        Session.clear();
        assertThrows(IllegalStateException.class, () -> admin.createAlgorithm(new Algorithm(null, "X", AlgorithmType.STREAM)));
    }
}
