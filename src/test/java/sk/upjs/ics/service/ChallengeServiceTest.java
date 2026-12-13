package sk.upjs.ics.service;

import org.junit.jupiter.api.Test;
import sk.upjs.ics.dao.AbstractDaoTest;
import sk.upjs.ics.entity.Achievement;
import sk.upjs.ics.entity.AlgorithmType;
import sk.upjs.ics.entity.Attempt;
import sk.upjs.ics.entity.Challenge;
import sk.upjs.ics.entity.Hint;
import sk.upjs.ics.entity.User;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

/** Business logic of solving a challenge, tested end to end against the real database. */
class ChallengeServiceTest extends AbstractDaoTest {

    private final AchievementService achievementService = new AchievementService(achievementDao, attemptDao, userDao);
    private final ChallengeService service = new ChallengeService(attemptDao, userDao, hintDao, achievementService, TRANSACTIONS);

    // reward 100, difficulty 2 -> 120 s par time
    private Challenge challenge() {
        return challengeDao.create(new Challenge(null, newAlgorithm("Caesar", AlgorithmType.SUBSTITUTION).id(),
                "KHOOR", "HELLO", 2, 100));
    }

    @Test
    void startCreatesAnInProgressAttempt() {
        User user = newUser("alice");
        Attempt attempt = service.start(user, challenge());
        assertNull(attempt.isSuccessful());
        assertEquals(1, userDao.findById(user.id()).attempts().size());
    }

    @Test
    void everyOpeningCreatesANewAttempt() {
        User user = newUser("alice");
        Challenge c = challenge();
        assertNotEquals(service.start(user, c).id(), service.start(user, c).id());
        assertEquals(2, userDao.findById(user.id()).attempts().size());
    }

    @Test
    void wrongAnswerChangesNothing() {
        User user = newUser("alice");
        Challenge c = challenge();
        Attempt attempt = service.start(user, c);
        var result = service.submit(user, attempt, c, "WRONG", 10);
        assertFalse(result.correct());
        assertEquals(0, result.points());
        assertFalse(result.alreadySolved());
        assertTrue(result.newAchievements().isEmpty());
        assertNull(attemptDao.findById(attempt.id()).isSuccessful());
        assertEquals(0, userDao.findById(user.id()).totalScore());
    }

    @Test
    void rightAnswerMarksTheAttemptAddsPointsAndUnlocksAchievements() {
        User user = newUser("alice");
        Challenge c = challenge();
        Achievement first = newAchievement("First Solve", "{\"type\": \"FIRST_SOLVE\"}");
        Attempt attempt = service.start(user, c);

        var result = service.submit(user, attempt, c, " hello ", 100);

        assertTrue(result.correct());
        assertEquals(100, result.points());
        assertFalse(result.alreadySolved());
        assertEquals(List.of(first), result.newAchievements());
        User after = userDao.findById(user.id());
        assertEquals(100, after.totalScore());
        assertTrue(after.hasAchievement(first));
        assertEquals(Boolean.TRUE, attemptDao.findById(attempt.id()).isSuccessful());
        assertEquals(100, attemptDao.findById(attempt.id()).timeTakenSeconds());
    }

    @Test
    void slowSolutionGivesFewerPoints() {
        User user = newUser("alice");
        Challenge c = challenge();
        var result = service.submit(user, service.start(user, c), c, "HELLO", 240);   // twice the par time
        assertEquals(75, result.points());
        assertEquals(75, userDao.findById(user.id()).totalScore());
    }

    @Test
    void solvingTheSameChallengeAgainGivesNoPointsAndNoSecondAchievement() {
        User user = newUser("alice");
        Challenge c = challenge();
        newAchievement("First Solve", "{\"type\": \"FIRST_SOLVE\"}");
        service.submit(user, service.start(user, c), c, "HELLO", 10);

        var again = service.submit(userDao.findById(user.id()), service.start(user, c), c, "HELLO", 10);

        assertTrue(again.correct());
        assertTrue(again.alreadySolved());
        assertEquals(0, again.points());
        assertTrue(again.newAchievements().isEmpty());
        User after = userDao.findById(user.id());
        assertEquals(100, after.totalScore());                         // only the first solve counted
        assertEquals(1, after.achievements().size());
        assertEquals(1, attemptDao.countSolvedChallenges(user.id()));  // two solved attempts, ONE solved challenge
    }

    @Test
    void abandonSavesTheTimeAndMarksTheAttemptUnfinished() {
        User user = newUser("alice");
        Attempt attempt = service.start(user, challenge());
        service.abandon(attempt, 33);
        Attempt saved = attemptDao.findById(attempt.id());
        assertEquals(Boolean.FALSE, saved.isSuccessful());
        assertEquals(33, saved.timeTakenSeconds());
    }

    @Test
    void solvingIsAtomicIfSomethingFailsNothingIsSaved() {
        User user = newUser("alice");
        Challenge c = challenge();
        Attempt attempt = service.start(user, c);
        AchievementService failing = new AchievementService(achievementDao, attemptDao, userDao) {
            @Override
            public List<Achievement> unlockNew(User freshUser) {
                throw new IllegalStateException("simulated failure at the last step");
            }
        };
        ChallengeService broken = new ChallengeService(attemptDao, userDao, hintDao, failing, TRANSACTIONS);

        assertThrows(IllegalStateException.class, () -> broken.submit(user, attempt, c, "HELLO", 10));

        assertNull(attemptDao.findById(attempt.id()).isSuccessful(), "attempt must be rolled back");
        assertEquals(0, userDao.findById(user.id()).totalScore(), "points must be rolled back");
    }

    @Test
    void availableHintsAreAllHintsOfTheChallengeCheapestFirstAndNotRevealed() {
        Challenge c = challenge();
        Challenge other = challenge();
        Hint expensive = hintDao.create(new Hint(null, c.id(), "expensive", 30));
        hintDao.create(new Hint(null, other.id(), "other challenge", 1));
        Hint cheap = hintDao.create(new Hint(null, c.id(), "cheap", 5));

        Map<Hint, Boolean> hints = service.availableHints(c);

        assertEquals(List.of(cheap, expensive), List.copyOf(hints.keySet()));      // the order is kept (LinkedHashMap)
        assertTrue(hints.values().stream().noneMatch(revealed -> revealed));
        assertTrue(service.availableHints(other).size() == 1);
    }

    @Test
    void aChallengeWithoutHintsHasNoAvailableHints() {
        assertTrue(service.availableHints(challenge()).isEmpty());
    }
}
