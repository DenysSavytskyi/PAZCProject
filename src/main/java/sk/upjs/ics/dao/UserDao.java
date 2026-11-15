package sk.upjs.ics.dao;
import sk.upjs.ics.entity.User;
import sk.upjs.ics.exception.NotFoundException;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.Map;

public interface UserDao {
    User create(User user);
    User findById(Long userId) throws NotFoundException;
    User findByUsername(String username) throws NotFoundException;
    List<User> findAll();
    void addScore(Long userId, int delta) throws NotFoundException;
    boolean unlockAchievement(Long userId, Long achievementId);
    Map<Long, OffsetDateTime> findUnlockedAchievementIds(Long userId);
}
