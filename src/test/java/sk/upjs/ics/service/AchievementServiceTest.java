package sk.upjs.ics.service;

import org.junit.jupiter.api.Test;
import sk.upjs.ics.dao.AbstractDaoTest;
import sk.upjs.ics.dao.AttemptDao;
import sk.upjs.ics.entity.Achievement;
import sk.upjs.ics.entity.AlgorithmType;
import sk.upjs.ics.entity.Challenge;
import sk.upjs.ics.entity.User;

import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.*;

class AchievementServiceTest extends AbstractDaoTest {

    private final AchievementService service = new AchievementService(achievementDao, attemptDao, userDao);

    private Challenge challenge() {
        return newChallenge(newAlgorithm("Caesar", AlgorithmType.SUBSTITUTION), 1, 10);
    }

    @Test
    void unlocksOnlyAchievementsWhoseCriterionIsMet() {
        User user = newUser("alice");
        Achievement first = newAchievement("First Solve", "{\"type\": \"FIRST_SOLVE\"}");
        Achievement three = newAchievement("Three", "{\"type\": \"SOLVE_COUNT\", \"count\": 3}");
        assertTrue(service.unlockNew(userDao.findById(user.id())).isEmpty());          // nothing solved yet

        attempt(user, challenge(), true, 10);
        assertEquals(List.of(first), service.unlockNew(userDao.findById(user.id())));
        assertFalse(userDao.findById(user.id()).hasAchievement(three));
    }

    @Test
    void anAchievementAlreadyOwnedIsNeverUnlockedOrEvenEvaluatedAgain() {
        User user = newUser("alice");
        Achievement first = newAchievement("First Solve", "{\"type\": \"FIRST_SOLVE\"}");
        attempt(user, challenge(), true, 10);
        assertEquals(1, service.unlockNew(userDao.findById(user.id())).size());

        // second run with a fresh snapshot: the criterion must not even be asked (no attempt statistics are read)
        AtomicInteger statisticsQueries = new AtomicInteger();
        AttemptDao counting = (AttemptDao) java.lang.reflect.Proxy.newProxyInstance(
                getClass().getClassLoader(), new Class<?>[]{AttemptDao.class},
                (proxy, method, args) -> {
                    statisticsQueries.incrementAndGet();
                    return method.invoke(attemptDao, args);
                });
        AchievementService countingService = new AchievementService(achievementDao, counting, userDao);
        assertTrue(countingService.unlockNew(userDao.findById(user.id())).isEmpty());
        assertEquals(0, statisticsQueries.get());
        assertEquals(1, userDao.findById(user.id()).achievements().size());
    }

    @Test
    void aStaleSnapshotCannotCreateADuplicateEither() {
        User user = newUser("alice");
        newAchievement("First Solve", "{\"type\": \"FIRST_SOLVE\"}");
        attempt(user, challenge(), true, 10);
        User stale = userDao.findById(user.id());                                       // does not know the achievement yet

        assertEquals(1, service.unlockNew(stale).size());
        assertTrue(service.unlockNew(stale).isEmpty(), "the database primary key protects against a repeat");
        assertEquals(1, userDao.findById(user.id()).achievements().size());
    }

    @Test
    void aBrokenCriterionIsSkippedInsteadOfBreakingEverything() {
        User user = newUser("alice");
        JDBC.update("INSERT INTO achievement (name, description, criteria) VALUES ('Broken', 'x', '{\"type\": \"UNKNOWN\"}'::jsonb)");
        Achievement first = newAchievement("First Solve", "{\"type\": \"FIRST_SOLVE\"}");
        attempt(user, challenge(), true, 10);
        assertEquals(List.of(first), service.unlockNew(userDao.findById(user.id())));
    }
}
