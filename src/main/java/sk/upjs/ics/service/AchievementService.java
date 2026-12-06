package sk.upjs.ics.service;

import sk.upjs.ics.achievement.AchievementCriterion;
import sk.upjs.ics.achievement.AchievementCriterionFactory;
import sk.upjs.ics.dao.AchievementDao;
import sk.upjs.ics.dao.AttemptDao;
import sk.upjs.ics.dao.DaoFactory;
import sk.upjs.ics.dao.UserDao;
import sk.upjs.ics.entity.Achievement;
import sk.upjs.ics.entity.User;

import java.util.ArrayList;
import java.util.List;

public class AchievementService {

    private final AchievementDao achievementDao;
    private final AttemptDao attemptDao;
    private final UserDao userDao;

    public AchievementService(AchievementDao achievementDao, AttemptDao attemptDao, UserDao userDao) {
        this.achievementDao = achievementDao;
        this.attemptDao = attemptDao;
        this.userDao = userDao;
    }

    public static AchievementService create() {
        DaoFactory f = DaoFactory.INSTANCE;
        return new AchievementService(f.getAchievementDao(), f.getAttemptDao(), f.getUserDao());
    }

    /**
     * Checks every achievement the user does NOT own yet and unlocks the ones whose criterion is met.
     * Repeat protection: (1) achievements already in {@code freshUser.achievements()} are skipped, their criterion is
     * not even evaluated; (2) the DB primary key + ON CONFLICT DO NOTHING makes unlockAchievement return false on a repeat.
     *
     * @param freshUser a user read AFTER the latest score/attempt update (never a stale Session snapshot)
     * @return achievements unlocked right now (for the "achievement unlocked" dialog)
     */
    public List<Achievement> unlockNew(User freshUser) {
        List<Achievement> unlocked = new ArrayList<>();
        for (Achievement achievement : achievementDao.findAll()) {
            if (freshUser.hasAchievement(achievement)) {
                continue;
            }
            AchievementCriterion criterion;
            try {
                criterion = AchievementCriterionFactory.create(achievement.criteria());
            } catch (IllegalArgumentException brokenCriterion) {
                continue;                                  // a badly edited achievement must never break solving a challenge
            }
            if (criterion.isMet(freshUser, attemptDao) && userDao.unlockAchievement(freshUser.id(), achievement.id())) {
                unlocked.add(achievement);
            }
        }
        return List.copyOf(unlocked);
    }
}
