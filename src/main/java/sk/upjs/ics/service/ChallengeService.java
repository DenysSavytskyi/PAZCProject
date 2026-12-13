package sk.upjs.ics.service;

import org.springframework.transaction.support.TransactionTemplate;
import sk.upjs.ics.dao.AttemptDao;
import sk.upjs.ics.dao.DaoFactory;
import sk.upjs.ics.dao.HintDao;
import sk.upjs.ics.dao.UserDao;
import sk.upjs.ics.entity.*;

import java.util.List;
import java.util.LinkedHashMap;
import java.util.Map;

public class ChallengeService {

    /** @param points points added to the score (0 if the challenge had been solved before) */
    public record SolveResult(boolean correct, int points, boolean alreadySolved, List<Achievement> newAchievements) {
        static SolveResult wrong() {
            return new SolveResult(false, 0, false, List.of());
        }
    }

    private final AttemptDao attemptDao;
    private final UserDao userDao;
    private final HintDao hintDao;
    private final AchievementService achievementService;
    private final TransactionTemplate transactionTemplate;

    public ChallengeService(AttemptDao attemptDao, UserDao userDao, HintDao hintDao,
                            AchievementService achievementService, TransactionTemplate transactionTemplate) {
        this.attemptDao = attemptDao;
        this.userDao = userDao;
        this.hintDao = hintDao;
        this.achievementService = achievementService;
        this.transactionTemplate = transactionTemplate;
    }

    public static ChallengeService create() {
        DaoFactory f = DaoFactory.INSTANCE;
        return new ChallengeService(f.getAttemptDao(), f.getUserDao(), f.getHintDao(), AchievementService.create(), f.getTransactionTemplate());
    }

    /** Opening a challenge always creates a NEW attempt (is_successful NULL = in progress). */
    public Attempt start(User user, Challenge challenge) {
        return attemptDao.start(user.id(), challenge.id());
    }

    /** The user left the challenge: the attempt is marked unfinished and keeps the time spent. */
    public void abandon(Attempt attempt, int seconds) {
        attemptDao.markUnfinished(attempt.id(), seconds);
    }

    /**
     * Wrong answer: nothing is written, the attempt continues.
     * Right answer: attempt + score + achievements are written in ONE transaction (all or nothing).
     */
    public SolveResult submit(User user, Attempt attempt, Challenge challenge, String answer, int seconds) {
        if (!AnswerChecker.matches(challenge.plainText(), answer)) {
            return SolveResult.wrong();
        }
        return transactionTemplate.execute(status -> {
            // must be read BEFORE markSolved, otherwise every challenge would look "already solved"
            boolean alreadySolved = attemptDao.findSolvedChallengeIds(user.id()).contains(challenge.id());
            int points = ScoreCalculator.calculate(challenge.rewardPoints(), challenge.difficultyLevel(),
                    seconds, alreadySolved);
            attemptDao.markSolved(attempt.id(), seconds);
            if (points > 0) {
                userDao.addScore(user.id(), points);
            }
            User fresh = userDao.findById(user.id());
            List<Achievement> unlocked = achievementService.unlockNew(fresh);
            return new SolveResult(true, points, alreadySolved, unlocked);
        });
    }

    /**
     * All hints of the challenge, cheapest first. The value tells whether the hint has been revealed already
     * (always false at the start). Whether the user can afford a hint is decided by the window.
     */
    public Map<Hint, Boolean> availableHints(Challenge challenge) {
        Map<Hint, Boolean> hints = new LinkedHashMap<>();                  // keeps the order of findByChallengeId
        for (Hint hint : hintDao.findByChallengeId(challenge.id())) {
            hints.put(hint, false);
        }
        return hints;
    }
}
