package sk.upjs.ics.service;

import sk.upjs.ics.achievement.AchievementCriterionFactory;
import sk.upjs.ics.dao.*;
import sk.upjs.ics.entity.*;
import sk.upjs.ics.exception.BadRequestException;
import sk.upjs.ics.session.Session;

/**
 * Everything an administrator may change: algorithms, lessons, challenges, hints and achievements.
 * Every method first checks Session.requireAdmin() and validates the entity (Bean Validation).
 * The admin controller must call ONLY this service for writing, never the DAOs directly.
 */
public class AdminService {

    private final AlgorithmDao algorithmDao;
    private final LessonDao lessonDao;
    private final ChallengeDao challengeDao;
    private final HintDao hintDao;
    private final AchievementDao achievementDao;

    public AdminService(AlgorithmDao algorithmDao, LessonDao lessonDao, ChallengeDao challengeDao,
                        HintDao hintDao, AchievementDao achievementDao) {
        this.algorithmDao = algorithmDao;
        this.lessonDao = lessonDao;
        this.challengeDao = challengeDao;
        this.hintDao = hintDao;
        this.achievementDao = achievementDao;
    }

    public static AdminService create() {
        DaoFactory f = DaoFactory.INSTANCE;
        return new AdminService(f.getAlgorithmDao(), f.getLessonDao(), f.getChallengeDao(), f.getHintDao(), f.getAchievementDao());
    }

    // ---- algorithms
    public Algorithm createAlgorithm(Algorithm a) { check(a); return algorithmDao.create(a); }
    public Algorithm updateAlgorithm(Algorithm a) { check(a); return algorithmDao.update(a); }
    public Algorithm deleteAlgorithm(Algorithm a) { Session.requireAdmin(); return algorithmDao.delete(a); }

    // ---- lessons
    public Lesson createLesson(Lesson l) { check(l); return lessonDao.create(l); }
    public Lesson updateLesson(Lesson l) { check(l); return lessonDao.update(l); }
    public Lesson deleteLesson(Lesson l) { Session.requireAdmin(); return lessonDao.delete(l); }

    // ---- challenges
    public Challenge createChallenge(Challenge c) { check(c); return challengeDao.create(c); }
    public Challenge updateChallenge(Challenge c) { check(c); return challengeDao.update(c); }
    public Challenge deleteChallenge(Challenge c) { Session.requireAdmin(); return challengeDao.delete(c); }

    // ---- hints
    public Hint createHint(Hint h) { check(h); return hintDao.create(h); }
    public Hint updateHint(Hint h) { check(h); return hintDao.update(h); }
    public Hint deleteHint(Hint h) { Session.requireAdmin(); return hintDao.delete(h); }

    // ---- achievements (criteria must be a valid JSON understood by AchievementCriterionFactory)
    public Achievement createAchievement(Achievement a) { checkAchievement(a); return achievementDao.create(a); }
    public Achievement updateAchievement(Achievement a) { checkAchievement(a); return achievementDao.update(a); }
    public Achievement deleteAchievement(Achievement a) { Session.requireAdmin(); return achievementDao.delete(a); }

    private static <T> void check(T entity) {
        Session.requireAdmin();
        EntityValidator.validate(entity);
    }

    private static void checkAchievement(Achievement a) {
        check(a);
        try {
            AchievementCriterionFactory.create(a.criteria());
        } catch (IllegalArgumentException e) {
            throw new BadRequestException("Invalid criteria: " + e.getMessage(), "admin.error.criteria");
        }
    }
}
