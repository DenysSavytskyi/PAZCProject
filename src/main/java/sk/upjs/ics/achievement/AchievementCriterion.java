package sk.upjs.ics.achievement;

import sk.upjs.ics.dao.AttemptDao;
import sk.upjs.ics.entity.User;

/** One rule that decides whether a user deserves an achievement. Created from the JSON in achievement.criteria. */
@FunctionalInterface
public interface AchievementCriterion {

    /** @param user a FRESH user (read after the latest score update); attemptDao answers statistics questions */
    boolean isMet(User user, AttemptDao attemptDao);
}
