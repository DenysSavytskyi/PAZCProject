package sk.upjs.ics.dao;

import org.junit.jupiter.api.Test;
import sk.upjs.ics.entity.*;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class IntegrationTest {

    private final PostgresUserDaoTest userHelper = new PostgresUserDaoTest();
    private final PostgresHintDaoTest hintHelper = new PostgresHintDaoTest();
    private final PostgresChallengeDaoTest challengeHelper = new PostgresChallengeDaoTest();
    private final PostgresAttemptDaoTest attemptHelper = new PostgresAttemptDaoTest();
    private final PostgresAlgorithmDaoTest algorithmHelper = new PostgresAlgorithmDaoTest();
    private final PostgresAchievementDaoTest achievementHelper = new PostgresAchievementDaoTest();

    @Test
    void testIntegration() {
        userHelper.setUp();
        hintHelper.setUp();
        challengeHelper.setUp();
        attemptHelper.setUp();
        algorithmHelper.setUp();
        achievementHelper.setUp();

        User user = userHelper.createUser();
        assertNotNull(user);

        Achievement achievement = achievementHelper.createAchievement();
        assertNotNull(achievement);

        Algorithm algorithm = algorithmHelper.createAlgorithm();
        assertNotNull(algorithm);

        Challenge challenge = challengeHelper.createChallenge();
        assertNotNull(challenge);

        Attempt attempt = attemptHelper.startAttempt(user.id(), challenge.id());
        assertNotNull(attempt);

        Hint hint = hintHelper.createHint();
        assertNotNull(hint);

    }
}
