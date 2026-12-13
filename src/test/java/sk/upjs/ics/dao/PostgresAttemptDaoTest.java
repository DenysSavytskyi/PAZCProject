package sk.upjs.ics.dao;

import org.junit.jupiter.api.Test;
import sk.upjs.ics.entity.Algorithm;
import sk.upjs.ics.entity.AlgorithmType;
import sk.upjs.ics.entity.Attempt;
import sk.upjs.ics.entity.Challenge;
import sk.upjs.ics.entity.User;
import sk.upjs.ics.exception.BadRequestException;
import sk.upjs.ics.exception.NotFoundException;

import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

/**
 * is_successful: TRUE = solved, FALSE = left (unfinished), NULL = in progress.
 * A challenge is "solved" when at least one attempt of the user is TRUE.
 */
class PostgresAttemptDaoTest extends AbstractDaoTest {

    private Algorithm sub;
    private Algorithm str;
    private User user;

    @org.junit.jupiter.api.BeforeEach
    void data() {
        sub = newAlgorithm("Caesar", AlgorithmType.SUBSTITUTION);
        str = newAlgorithm("RC4", AlgorithmType.STREAM);
        user = newUser("tester");
    }

    @Test
    void startCreatesAnInProgressAttemptWithZeroTime() {
        Challenge c = newChallenge(sub, 1, 10);
        Attempt a = attemptDao.start(user.id(), c.id());
        assertNotNull(a.id());
        assertEquals(c.id(), a.challengeId());
        assertNull(a.isSuccessful());
        assertEquals(0, a.timeTakenSeconds());
        assertNotNull(a.attemptDate());
    }

    @Test
    void startRejectsNullAndUnknownReferences() {
        Challenge c = newChallenge(sub, 1, 10);
        assertThrows(BadRequestException.class, () -> attemptDao.start(null, c.id()));
        assertThrows(BadRequestException.class, () -> attemptDao.start(user.id(), null));
        assertThrows(BadRequestException.class, () -> attemptDao.start(user.id(), 999L));
        assertThrows(BadRequestException.class, () -> attemptDao.start(999L, c.id()));
    }

    @Test
    void markSolvedAndMarkUnfinishedStoreResultAndTime() {
        Challenge c = newChallenge(sub, 1, 10);
        Long solved = attempt(user, c, true, 42);
        Long left = attempt(user, c, false, 17);
        Long open = attempt(user, c, null, 0);
        assertEquals(Boolean.TRUE, attemptDao.findById(solved).isSuccessful());
        assertEquals(42, attemptDao.findById(solved).timeTakenSeconds());
        assertEquals(Boolean.FALSE, attemptDao.findById(left).isSuccessful());
        assertEquals(17, attemptDao.findById(left).timeTakenSeconds());
        assertNull(attemptDao.findById(open).isSuccessful());
        assertThrows(NotFoundException.class, () -> attemptDao.markSolved(999L, 1));
        assertThrows(BadRequestException.class, () -> attemptDao.markUnfinished(left, -1));
    }

    @Test
    void findByUserIdReturnsOnlyHisAttemptsNewestFirst() {
        User other = newUser("other");
        Challenge c = newChallenge(sub, 1, 10);
        Long first = attempt(user, c, false, 5);
        Long second = attempt(user, c, true, 6);
        attempt(other, c, true, 7);
        assertEquals(java.util.List.of(second, first), attemptDao.findByUserId(user.id()).stream().map(Attempt::id).toList());
        assertEquals(3, attemptDao.findAll().size());
        assertThrows(NotFoundException.class, () -> attemptDao.findById(999L));
    }

    @Test
    void solvedUnsolvedAndUnfinishedChallengeIds() {
        Challenge solvedLater = newChallenge(sub, 1, 10);     // failed first, solved later -> solved
        Challenge neverSolved = newChallenge(sub, 2, 20);     // only left -> unsolved
        Challenge inProgress = newChallenge(sub, 3, 30);      // NULL attempt -> unsolved AND unfinished
        Challenge untouched = newChallenge(sub, 4, 40);       // never opened -> neither

        attempt(user, solvedLater, false, 5);
        attempt(user, solvedLater, true, 9);
        attempt(user, neverSolved, false, 3);
        attempt(user, inProgress, null, 0);

        assertEquals(Set.of(solvedLater.id()), attemptDao.findSolvedChallengeIds(user.id()));
        assertEquals(Set.of(neverSolved.id(), inProgress.id()), attemptDao.findUnsolvedChallengeIds(user.id()));
        assertEquals(Set.of(inProgress.id()), attemptDao.findUnfinishedChallengeIds(user.id()));
        assertFalse(attemptDao.findUnsolvedChallengeIds(user.id()).contains(untouched.id()));
        assertTrue(attemptDao.findSolvedChallengeIds(newUser("nobody").id()).isEmpty());
    }

    @Test
    void countSolvedChallengesCountsDistinctChallenges() {
        Challenge a = newChallenge(sub, 1, 10);
        Challenge b = newChallenge(sub, 1, 10);
        attempt(user, a, true, 10);
        attempt(user, a, true, 12);          // the same challenge solved again must not be counted twice
        attempt(user, b, false, 5);
        assertEquals(1, attemptDao.countSolvedChallenges(user.id()));
        attempt(user, b, true, 5);
        assertEquals(2, attemptDao.countSolvedChallenges(user.id()));
    }

    @Test
    void countSolvedChallengesByTypeJoinsTheAlgorithm() {
        Challenge s1 = newChallenge(sub, 1, 10);
        Challenge s2 = newChallenge(sub, 1, 10);
        Challenge r1 = newChallenge(str, 1, 10);
        attempt(user, s1, true, 10);
        attempt(user, s2, true, 10);
        attempt(user, r1, false, 10);
        assertEquals(2, attemptDao.countSolvedChallengesByType(user.id(), AlgorithmType.SUBSTITUTION));
        assertEquals(0, attemptDao.countSolvedChallengesByType(user.id(), AlgorithmType.STREAM));
        assertEquals(0, attemptDao.countSolvedChallengesByType(user.id(), AlgorithmType.TRANSPOSITION));
    }

    @Test
    void existsSolvedWithinSecondsUsesInclusiveLimitAndIgnoresUnsolved() {
        Challenge c = newChallenge(sub, 1, 10);
        attempt(user, c, false, 5);          // fast but not solved
        assertFalse(attemptDao.existsSolvedWithinSeconds(user.id(), 100));
        attempt(user, c, true, 30);
        assertTrue(attemptDao.existsSolvedWithinSeconds(user.id(), 30));
        assertFalse(attemptDao.existsSolvedWithinSeconds(user.id(), 29));
    }

    @Test
    void existsSolvedWithDifficultyAtLeastUsesTheChallengeDifficulty() {
        Challenge easy = newChallenge(sub, 2, 10);
        Challenge hard = newChallenge(sub, 5, 10);
        attempt(user, easy, true, 10);
        attempt(user, hard, false, 10);      // hard one only left
        assertTrue(attemptDao.existsSolvedWithDifficultyAtLeast(user.id(), 2));
        assertFalse(attemptDao.existsSolvedWithDifficultyAtLeast(user.id(), 3));
        attempt(user, hard, true, 10);
        assertTrue(attemptDao.existsSolvedWithDifficultyAtLeast(user.id(), 5));
    }

    @Test
    void markSolvedRejectsMissingIdAndNegativeTime() {
        assertThrows(BadRequestException.class, () -> attemptDao.markSolved(null, 5));
        assertThrows(BadRequestException.class, () -> attemptDao.markUnfinished(null, 5));
        Challenge c = newChallenge(sub, 1, 10);
        Long id = attempt(user, c, null, 0);
        assertThrows(BadRequestException.class, () -> attemptDao.markSolved(id, -1));
        assertNull(attemptDao.findById(id).isSuccessful());                       // nothing was written
    }

    @Test
    void anAttemptCanBeSolvedAfterBeingLeft() {
        Challenge c = newChallenge(sub, 1, 10);
        Long id = attempt(user, c, false, 5);
        attemptDao.markSolved(id, 8);
        assertEquals(Boolean.TRUE, attemptDao.findById(id).isSuccessful());
        assertEquals(8, attemptDao.findById(id).timeTakenSeconds());
    }

    @Test
    void statisticsOfAUserWithoutAttemptsAreEmptyOrZero() {
        User nobody = newUser("nobody");
        assertEquals(0, attemptDao.countSolvedChallenges(nobody.id()));
        assertEquals(0, attemptDao.countSolvedChallengesByType(nobody.id(), AlgorithmType.STREAM));
        assertFalse(attemptDao.existsSolvedWithinSeconds(nobody.id(), 1000));
        assertFalse(attemptDao.existsSolvedWithDifficultyAtLeast(nobody.id(), 1));
        assertTrue(attemptDao.findUnsolvedChallengeIds(nobody.id()).isEmpty());
        assertTrue(attemptDao.findUnfinishedChallengeIds(nobody.id()).isEmpty());
        assertTrue(attemptDao.findByUserId(nobody.id()).isEmpty());
        assertTrue(attemptDao.findAll().isEmpty());
    }

    @Test
    void aChallengeSolvedByAnotherUserIsStillUnsolvedForMe() {
        User other = newUser("other");
        Challenge c = newChallenge(sub, 1, 10);
        attempt(other, c, true, 10);
        attempt(user, c, false, 10);
        assertEquals(Set.of(c.id()), attemptDao.findUnsolvedChallengeIds(user.id()));
        assertTrue(attemptDao.findSolvedChallengeIds(user.id()).isEmpty());
    }
}
