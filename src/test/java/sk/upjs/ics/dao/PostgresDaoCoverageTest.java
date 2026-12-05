package sk.upjs.ics.dao;

import com.zaxxer.hikari.HikariDataSource;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.jdbc.core.JdbcTemplate;
import sk.upjs.ics.TestFactory;
import sk.upjs.ics.entity.Achievement;
import sk.upjs.ics.entity.Algorithm;
import sk.upjs.ics.entity.AlgorithmType;
import sk.upjs.ics.entity.Attempt;
import sk.upjs.ics.entity.Challenge;
import sk.upjs.ics.entity.Hint;
import sk.upjs.ics.entity.Lesson;
import sk.upjs.ics.entity.User;
import sk.upjs.ics.exception.BadRequestException;
import sk.upjs.ics.exception.NotFoundException;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.Map;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class PostgresDaoCoverageTest {

    private HikariDataSource dataSource;
    private JdbcTemplate jdbc;
    private PostgresAlgorithmDao algorithms;
    private PostgresLessonDao lessons;
    private PostgresChallengeDao challenges;
    private PostgresHintDao hints;
    private PostgresAttemptDao attempts;
    private PostgresAchievementDao achievements;
    private PostgresUserDao users;

    @BeforeEach
    void setUp() {
        var postgres = TestFactory.INSTANCE.getPostgres();
        dataSource = new HikariDataSource();
        dataSource.setJdbcUrl(postgres.getJdbcUrl());
        dataSource.setUsername(postgres.getUsername());
        dataSource.setPassword(postgres.getPassword());
        jdbc = new JdbcTemplate(dataSource);
        jdbc.execute("""
                TRUNCATE "user_achievement", attempt, hint, challenge, lesson,
                         achievement, algorithm, "user" RESTART IDENTITY CASCADE
                """);
        algorithms = new PostgresAlgorithmDao(jdbc);
        lessons = new PostgresLessonDao(jdbc);
        challenges = new PostgresChallengeDao(jdbc);
        hints = new PostgresHintDao(jdbc);
        attempts = new PostgresAttemptDao(jdbc);
        achievements = new PostgresAchievementDao(jdbc);
        users = new PostgresUserDao(jdbc);
    }

    @AfterEach
    void tearDown() {
        dataSource.close();
    }

    @Test
    void algorithmDaoCoversCrudValidationOrderingAndMissingRows() {
        assertThrows(BadRequestException.class, () -> algorithms.create(null));
        assertThrows(BadRequestException.class,
                () -> algorithms.create(new Algorithm(1L, "Already saved", AlgorithmType.STREAM)));

        Algorithm zebra = algorithms.create(new Algorithm(null, "Zebra", AlgorithmType.STREAM));
        Algorithm alpha = algorithms.create(new Algorithm(null, "Alpha", AlgorithmType.SUBSTITUTION));
        assertEquals(alpha, algorithms.findById(alpha.id()));
        assertEquals(List.of(alpha, zebra), algorithms.findAll());

        Algorithm updated = algorithms.update(new Algorithm(alpha.id(), "Beta", AlgorithmType.TRANSPOSITION));
        assertEquals("Beta", updated.name());
        assertEquals(AlgorithmType.TRANSPOSITION, updated.type());
        assertEquals(updated, algorithms.delete(updated));
        assertThrows(NotFoundException.class, () -> algorithms.findById(alpha.id()));

        assertThrows(BadRequestException.class, () -> algorithms.update(null));
        assertThrows(BadRequestException.class,
                () -> algorithms.update(new Algorithm(null, "No ID", AlgorithmType.STREAM)));
        assertThrows(BadRequestException.class, () -> algorithms.delete(null));
        assertThrows(BadRequestException.class,
                () -> algorithms.delete(new Algorithm(null, "No ID", AlgorithmType.STREAM)));
        assertThrows(NotFoundException.class,
                () -> algorithms.update(new Algorithm(999L, "Missing", AlgorithmType.STREAM)));
        assertThrows(NotFoundException.class,
                () -> algorithms.delete(new Algorithm(999L, "Missing", AlgorithmType.STREAM)));
    }

    @Test
    void lessonDaoCoversCrudFilteringNullableAlgorithmAndValidation() {
        Algorithm algorithm = insertAlgorithm("Caesar", AlgorithmType.SUBSTITUTION);
        Lesson first = lessons.create(new Lesson(null, algorithm.id(), "First", "Intro"));
        Lesson second = lessons.create(new Lesson(null, algorithm.id(), "Second", "Details"));
        Lesson unlinked = lessons.create(new Lesson(null, null, "Unlinked", null));

        assertEquals(first, lessons.findById(first.id()));
        assertEquals(List.of(first, second, unlinked), lessons.findAll());
        assertEquals(List.of(first, second), lessons.findByAlgorithmId(algorithm.id()));

        Lesson updated = lessons.update(new Lesson(first.id(), algorithm.id(), "Updated", "Changed"));
        assertEquals("Changed", updated.contentText());
        assertEquals(updated, lessons.delete(updated));
        assertThrows(NotFoundException.class, () -> lessons.findById(first.id()));

        assertThrows(BadRequestException.class, () -> lessons.create(null));
        assertThrows(BadRequestException.class,
                () -> lessons.create(new Lesson(1L, algorithm.id(), "Existing", "Text")));
        assertThrows(BadRequestException.class, () -> lessons.update(null));
        assertThrows(BadRequestException.class,
                () -> lessons.update(new Lesson(null, algorithm.id(), "No ID", "Text")));
        assertThrows(BadRequestException.class, () -> lessons.delete(null));
        assertThrows(BadRequestException.class, () -> lessons.delete(new Lesson(null, null, "No ID", "")));
        assertThrows(NotFoundException.class,
                () -> lessons.update(new Lesson(999L, algorithm.id(), "Missing", "Text")));
        assertThrows(NotFoundException.class,
                () -> lessons.delete(new Lesson(999L, null, "Missing", "")));
    }

    @Test
    void challengeDaoCoversCrudFilteringOrderingAndValidation() {
        Algorithm algorithm = insertAlgorithm("Caesar", AlgorithmType.SUBSTITUTION);
        Challenge hard = challenges.create(new Challenge(null, algorithm.id(), "C", "P", 4, 40));
        Challenge easy = challenges.create(new Challenge(null, algorithm.id(), "C2", "P2", 1, 10));

        assertEquals(easy, challenges.findById(easy.id()));
        assertEquals(List.of(easy, hard), challenges.findByAlgorithmId(algorithm.id()));
        assertEquals(List.of(hard, easy), challenges.findAll());

        Challenge updated = challenges.update(new Challenge(hard.id(), algorithm.id(), "Updated", "Answer", 3, 25));
        assertEquals("Updated", updated.cipherText());
        assertEquals(updated, challenges.delete(updated));
        assertThrows(NotFoundException.class, () -> challenges.findById(hard.id()));

        assertThrows(BadRequestException.class, () -> challenges.create(null));
        assertThrows(BadRequestException.class, () -> challenges.create(
                new Challenge(1L, algorithm.id(), "C", "P", 1, 1)));
        assertThrows(BadRequestException.class, () -> challenges.update(null));
        assertThrows(BadRequestException.class,
                () -> challenges.update(new Challenge(null, algorithm.id(), "C", "P", 1, 1)));
        assertThrows(BadRequestException.class, () -> challenges.delete(null));
        assertThrows(BadRequestException.class,
                () -> challenges.delete(new Challenge(null, algorithm.id(), "C", "P", 1, 1)));
        assertThrows(NotFoundException.class, () -> challenges.update(
                new Challenge(999L, algorithm.id(), "C", "P", 1, 1)));
        assertThrows(NotFoundException.class, () -> challenges.delete(
                new Challenge(999L, algorithm.id(), "C", "P", 1, 1)));
    }

    @Test
    void hintDaoCoversCrudFilteringOrderingAndValidation() {
        Challenge challenge = insertChallenge(insertAlgorithm("Caesar", AlgorithmType.SUBSTITUTION));
        Hint expensive = hints.create(new Hint(null, challenge.id(), "Expensive", 8));
        Hint cheap = hints.create(new Hint(null, challenge.id(), "Cheap", 2));

        assertEquals(cheap, hints.findById(cheap.id()));
        assertEquals(List.of(cheap, expensive), hints.findByChallengeId(challenge.id()));
        assertEquals(List.of(expensive, cheap), hints.findAll());

        Hint updated = hints.update(new Hint(expensive.id(), challenge.id(), "Updated", 5));
        assertEquals("Updated", updated.hintText());
        assertEquals(updated, hints.delete(updated));
        assertThrows(NotFoundException.class, () -> hints.findById(expensive.id()));

        assertThrows(BadRequestException.class, () -> hints.create(null));
        assertThrows(BadRequestException.class,
                () -> hints.create(new Hint(1L, challenge.id(), "Existing", 0)));
        assertThrows(BadRequestException.class, () -> hints.update(null));
        assertThrows(BadRequestException.class, () -> hints.update(new Hint(null, challenge.id(), "No ID", 0)));
        assertThrows(BadRequestException.class, () -> hints.delete(null));
        assertThrows(BadRequestException.class, () -> hints.delete(new Hint(null, challenge.id(), "No ID", 0)));
        assertThrows(NotFoundException.class, () -> hints.update(new Hint(999L, challenge.id(), "Missing", 0)));
        assertThrows(NotFoundException.class, () -> hints.delete(new Hint(999L, challenge.id(), "Missing", 0)));
    }

    @Test
    void achievementDaoCoversCrudJsonbAndValidation() {
        Achievement created = achievements.create(new Achievement(null, "First", "Description",
                "{\"type\":\"FIRST_SOLVE\"}"));

        assertNotNull(created.id());
        assertEquals("{\"type\": \"FIRST_SOLVE\"}", created.criteria());
        assertEquals(created, achievements.findById(created.id()));
        assertEquals(List.of(created), achievements.findAll());

        Achievement updated = achievements.update(new Achievement(created.id(), "Updated", "New description",
                "{\"type\":\"SOLVE_COUNT\",\"count\":2}"));
        assertEquals("New description", updated.description());
        assertEquals(updated, achievements.delete(updated));
        assertThrows(NotFoundException.class, () -> achievements.findById(created.id()));

        assertThrows(BadRequestException.class, () -> achievements.create(null));
        assertThrows(BadRequestException.class,
                () -> achievements.create(new Achievement(1L, "Existing", "Description", "{}")));
        assertThrows(BadRequestException.class, () -> achievements.update(null));
        assertThrows(BadRequestException.class,
                () -> achievements.update(new Achievement(null, "No ID", "Description", "{}")));
        assertThrows(BadRequestException.class, () -> achievements.delete(null));
        assertThrows(BadRequestException.class,
                () -> achievements.delete(new Achievement(null, "No ID", "Description", "{}")));
        assertThrows(NotFoundException.class,
                () -> achievements.update(new Achievement(999L, "Missing", "Description", "{}")));
        assertThrows(NotFoundException.class,
                () -> achievements.delete(new Achievement(999L, "Missing", "Description", "{}")));
    }

    @Test
    void userDaoCoversCreationLookupScoreAchievementsAndNestedCollections() {
        assertThrows(BadRequestException.class, () -> users.create(null));
        assertThrows(BadRequestException.class,
                () -> users.create(user(1L, "with_id", "hash")));

        User user = users.create(user(null, "learner", "hash"));
        assertEquals(user.id(), users.findById(user.id()).id());
        assertEquals(user.id(), users.findByUsername("learner").id());
        assertEquals(List.of(user.id()), users.findAll().stream().map(User::id).toList());
        assertThrows(NotFoundException.class, () -> users.findById(999L));
        assertThrows(NotFoundException.class, () -> users.findByUsername("missing"));
        assertThrows(BadRequestException.class, () -> users.findById(null));

        assertThrows(BadRequestException.class, () -> users.create(user(null, "learner", "other")));
        users.addScore(user.id(), 15);
        users.addScore(user.id(), 7);
        assertEquals(22, users.findById(user.id()).totalScore());
        assertThrows(NotFoundException.class, () -> users.addScore(999L, 1));
        assertThrows(BadRequestException.class, () -> users.addScore(user.id(), -100));

        Achievement achievement = achievements.create(
                new Achievement(null, "Solved one", "First solve", "{\"type\":\"FIRST_SOLVE\"}"));
        assertTrue(users.unlockAchievement(user.id(), achievement.id()));
        assertFalse(users.unlockAchievement(user.id(), achievement.id()));
        assertEquals(Set.of(achievement.id()), users.findUnlockedAchievementIds(user.id()).keySet());
        assertThrows(BadRequestException.class, () -> users.unlockAchievement(user.id(), 999L));

        Challenge challenge = insertChallenge(insertAlgorithm("Vigenere", AlgorithmType.SUBSTITUTION));
        attempts.start(user.id(), challenge.id());
        User loaded = users.findById(user.id());
        assertEquals(1, loaded.attempts().size());
        assertTrue(loaded.hasAchievement(achievement));
        assertEquals("First solve", loaded.achievements().keySet().iterator().next().description());
    }

    @Test
    void attemptDaoCoversLifecycleQueriesAggregatesAndValidation() {
        User user = users.create(user(null, "attempt_user", "hash"));
        Algorithm substitution = insertAlgorithm("Caesar", AlgorithmType.SUBSTITUTION);
        Algorithm stream = insertAlgorithm("XOR", AlgorithmType.STREAM);
        Challenge solvedChallenge = insertChallenge(substitution, 2);
        Challenge unfinishedChallenge = insertChallenge(substitution, 4);
        Challenge untouchedChallenge = insertChallenge(stream, 5);

        assertThrows(BadRequestException.class, () -> attempts.start(null, solvedChallenge.id()));
        assertThrows(BadRequestException.class, () -> attempts.start(user.id(), null));

        Attempt solved = attempts.start(user.id(), solvedChallenge.id());
        assertNull(attempts.findById(solved.id()).isSuccessful());
        attempts.markSolved(solved.id(), 30);
        Attempt repeatedSolve = attempts.start(user.id(), solvedChallenge.id());
        attempts.markSolved(repeatedSolve.id(), 35);
        Attempt unfinished = attempts.start(user.id(), unfinishedChallenge.id());
        attempts.markUnfinished(unfinished.id(), 45);

        assertTrue(attempts.findById(solved.id()).isSuccessful());
        assertEquals(30, attempts.findById(solved.id()).timeTakenSeconds());
        assertNull(attempts.findById(unfinished.id()).isSuccessful());
        assertEquals(45, attempts.findById(unfinished.id()).timeTakenSeconds());
        assertEquals(3, attempts.findByUserId(user.id()).size());
        assertEquals(3, attempts.findAll().size());
        assertEquals(Set.of(solvedChallenge.id()), attempts.findSolvedChallengeIds(user.id()));
        assertEquals(Set.of(unfinishedChallenge.id(), untouchedChallenge.id()),
                attempts.findUnsolvedChallengeIds(user.id()));
        assertEquals(Set.of(unfinishedChallenge.id()), attempts.findUnfinishedChallengeIds(user.id()));
        assertEquals(1, attempts.countSolvedChallenges(user.id()));
        assertEquals(1, attempts.countSolvedChallengesByType(user.id(), AlgorithmType.SUBSTITUTION));
        assertEquals(0, attempts.countSolvedChallengesByType(user.id(), AlgorithmType.STREAM));
        assertTrue(attempts.existsSolvedWithinSeconds(user.id(), 30));
        assertFalse(attempts.existsSolvedWithinSeconds(user.id(), 29));
        assertTrue(attempts.existsSolvedWithDifficultyAtLeast(user.id(), 2));
        assertFalse(attempts.existsSolvedWithDifficultyAtLeast(user.id(), 3));
        assertThrows(NotFoundException.class, () -> attempts.findById(999L));
    }

    private Algorithm insertAlgorithm(String name, AlgorithmType type) {
        return algorithms.create(new Algorithm(null, name, type));
    }

    private Challenge insertChallenge(Algorithm algorithm) {
        return insertChallenge(algorithm, 1);
    }

    private Challenge insertChallenge(Algorithm algorithm, int difficulty) {
        return challenges.create(new Challenge(null, algorithm.id(), "cipher", "plain", difficulty, 20));
    }

    private User user(Long id, String username, String passwordHash) {
        return new User(id, Map.of(), List.of(), username, passwordHash, 0, OffsetDateTime.now(), false);
    }
}
