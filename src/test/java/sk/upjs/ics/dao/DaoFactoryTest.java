package sk.upjs.ics.dao;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/** The pool is created lazily and connects only when used, so no database is needed here. */
class DaoFactoryTest {

    @Test
    void everyDaoIsCreatedOnceAndReused() {
        DaoFactory f = DaoFactory.INSTANCE;
        try {
            assertSame(f.getUserDao(), f.getUserDao());
            assertSame(f.getAlgorithmDao(), f.getAlgorithmDao());
            assertSame(f.getLessonDao(), f.getLessonDao());
            assertSame(f.getChallengeDao(), f.getChallengeDao());
            assertSame(f.getHintDao(), f.getHintDao());
            assertSame(f.getAttemptDao(), f.getAttemptDao());
            assertSame(f.getAchievementDao(), f.getAchievementDao());
            assertInstanceOf(PostgresUserDao.class, f.getUserDao());
            assertSame(f.getDataSource(), f.getDataSource());
            assertSame(f.getJdbcOperations(), f.getJdbcOperations());
            assertSame(f.getTransactionTemplate(), f.getTransactionTemplate());
        } finally {
            f.close();
        }
    }

    @Test
    void closeThrowsTheCachedObjectsAwayAndTheFactoryWorksAgain() {
        DaoFactory f = DaoFactory.INSTANCE;
        UserDao before = f.getUserDao();
        f.close();
        UserDao after = f.getUserDao();
        assertNotSame(before, after);
        f.close();
        f.close();                                  // closing twice is harmless
    }
}
