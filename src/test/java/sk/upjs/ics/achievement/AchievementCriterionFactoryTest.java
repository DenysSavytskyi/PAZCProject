package sk.upjs.ics.achievement;

import org.junit.jupiter.api.Test;
import sk.upjs.ics.dao.AbstractDaoTest;
import sk.upjs.ics.entity.AlgorithmType;
import sk.upjs.ics.entity.Challenge;
import sk.upjs.ics.entity.User;

import static org.junit.jupiter.api.Assertions.*;

/** Parsing is tested without data; the rules are tested against a real database (they ask the AttemptDao). */
class AchievementCriterionFactoryTest extends AbstractDaoTest {

    @Test
    void everyTemplateIsAValidCriterion() {
        for (var template : AchievementCriterionFactory.TEMPLATES.entrySet()) {
            assertNotNull(AchievementCriterionFactory.create(template.getValue()), template.getKey());
            assertEquals(template.getKey(), AchievementCriterionFactory.typeOf(template.getValue()));
        }
    }

    @Test
    void invalidInputIsRejectedWithIllegalArgumentException() {
        assertThrows(IllegalArgumentException.class, () -> AchievementCriterionFactory.create(null));
        assertThrows(IllegalArgumentException.class, () -> AchievementCriterionFactory.create(" "));
        assertThrows(IllegalArgumentException.class, () -> AchievementCriterionFactory.create("not json"));
        assertThrows(IllegalArgumentException.class, () -> AchievementCriterionFactory.create("[1, 2]"));
        assertThrows(IllegalArgumentException.class, () -> AchievementCriterionFactory.create("{}"));
        assertThrows(IllegalArgumentException.class, () -> AchievementCriterionFactory.create("{\"type\": \"NOPE\"}"));
        assertThrows(IllegalArgumentException.class, () -> AchievementCriterionFactory.create("{\"type\": \"SOLVE_COUNT\"}"));
        assertThrows(IllegalArgumentException.class,
                () -> AchievementCriterionFactory.create("{\"type\": \"TYPE_SOLVE_COUNT\", \"algorithmType\": \"X\", \"count\": 1}"));
        assertEquals("?", AchievementCriterionFactory.typeOf("garbage"));
    }

    @Test
    void jsonThatWasEncodedTwiceIsStillUnderstood() {
        String twice = "\"{\\\"type\\\": \\\"FIRST_SOLVE\\\"}\"";
        assertNotNull(AchievementCriterionFactory.create(twice));
    }

    @Test
    void criteriaEvaluateTheUsersHistory() {
        User user = newUser("alice");
        var sub = newAlgorithm("Caesar", AlgorithmType.SUBSTITUTION);
        var trans = newAlgorithm("Rail", AlgorithmType.TRANSPOSITION);
        Challenge easy = newChallenge(sub, 1, 10);
        Challenge hard = newChallenge(trans, 5, 10);

        var firstSolve = AchievementCriterionFactory.create("{\"type\": \"FIRST_SOLVE\"}");
        var twoSolves = AchievementCriterionFactory.create("{\"type\": \"SOLVE_COUNT\", \"count\": 2}");
        var fast = AchievementCriterionFactory.create("{\"type\": \"FAST_SOLVE\", \"maxSeconds\": 20}");
        var rail = AchievementCriterionFactory.create("{\"type\": \"TYPE_SOLVE_COUNT\", \"algorithmType\": \"TRANSPOSITION\", \"count\": 1}");
        var difficult = AchievementCriterionFactory.create("{\"type\": \"DIFFICULTY_SOLVED\", \"minDifficulty\": 5}");
        var score = AchievementCriterionFactory.create("{\"type\": \"TOTAL_SCORE\", \"score\": 100}");

        assertFalse(firstSolve.isMet(user, attemptDao));
        attempt(user, easy, true, 15);
        assertTrue(firstSolve.isMet(user, attemptDao));
        assertTrue(fast.isMet(user, attemptDao));
        assertFalse(twoSolves.isMet(user, attemptDao));
        assertFalse(rail.isMet(user, attemptDao));
        assertFalse(difficult.isMet(user, attemptDao));
        attempt(user, hard, true, 200);
        assertTrue(twoSolves.isMet(user, attemptDao));
        assertTrue(rail.isMet(user, attemptDao));
        assertTrue(difficult.isMet(user, attemptDao));

        assertFalse(score.isMet(user, attemptDao));                                  // the user snapshot has 0 points
        userDao.addScore(user.id(), 100);
        assertTrue(score.isMet(userDao.findById(user.id()), attemptDao));
    }
}
