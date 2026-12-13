package sk.upjs.ics.dao;

import org.junit.jupiter.api.Test;
import sk.upjs.ics.entity.Achievement;
import sk.upjs.ics.exception.BadRequestException;
import sk.upjs.ics.exception.NotFoundException;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class PostgresAchievementDaoTest extends AbstractDaoTest {

    private static final String JSON = "{\"type\": \"SOLVE_COUNT\", \"count\": 3}";
    private static final String OTHER_JSON = "{\"type\": \"FIRST_SOLVE\"}";

    @Test
    void createStoresCriteriaAsAJsonObjectNotAsAString() {
        Achievement created = newAchievement("Getting Started", JSON);
        assertNotNull(created.id());
        // ->> works only on JSON OBJECTS (on a JSON string it would be NULL)
        String type = JDBC.queryForObject("SELECT criteria->>'type' FROM achievement WHERE id = ?", String.class, created.id());
        assertEquals("SOLVE_COUNT", type);
        assertEquals(created, achievementDao.findById(created.id()));
        assertEquals("description", created.description());
        assertTrue(created.criteria().contains("SOLVE_COUNT"));
    }

    @Test
    void createRejectsNullEntityWithIdInvalidJsonAndTooLongName() {
        assertThrows(BadRequestException.class, () -> achievementDao.create(null));
        assertThrows(BadRequestException.class, () -> achievementDao.create(new Achievement(1L, "Id", "d", JSON)));
        assertThrows(BadRequestException.class, () -> achievementDao.create(new Achievement(null, "Bad", "d", "not json")));
        assertThrows(BadRequestException.class, () -> achievementDao.create(new Achievement(null, "N".repeat(31), "d", JSON)));
    }

    @Test
    void findByIdOfMissingIdThrowsNotFound() {
        assertThrows(NotFoundException.class, () -> achievementDao.findById(999L));
    }

    @Test
    void findAllReturnsEverythingInIdOrder() {
        Achievement a = newAchievement("B", JSON);
        Achievement b = newAchievement("A", OTHER_JSON);
        assertEquals(List.of(a.id(), b.id()), achievementDao.findAll().stream().map(Achievement::id).toList());
    }

    @Test
    void updateChangesNameDescriptionAndCriteria() {
        Achievement a = newAchievement("A", JSON);
        Achievement updated = achievementDao.update(new Achievement(a.id(), "A2", "new description", OTHER_JSON));
        assertEquals("A2", updated.name());
        assertEquals("new description", updated.description());
        assertEquals("FIRST_SOLVE", JDBC.queryForObject("SELECT criteria->>'type' FROM achievement WHERE id = ?", String.class, a.id()));
    }

    @Test
    void updateRejectsNullMissingIdUnknownIdAndInvalidJson() {
        Achievement a = newAchievement("A", JSON);
        assertThrows(BadRequestException.class, () -> achievementDao.update(null));
        assertThrows(BadRequestException.class, () -> achievementDao.update(new Achievement(null, "A", "d", JSON)));
        assertThrows(NotFoundException.class, () -> achievementDao.update(new Achievement(999L, "A", "d", JSON)));
        assertThrows(BadRequestException.class, () -> achievementDao.update(new Achievement(a.id(), "A", "d", "{broken")));
    }

    @Test
    void deleteReturnsTheAchievementAndRemovesItFromUsersToo() {
        Achievement a = newAchievement("A", JSON);
        var user = newUser("tester");
        assertTrue(userDao.unlockAchievement(user.id(), a.id()));
        assertEquals(1, userDao.findById(user.id()).achievements().size());

        assertEquals(a, achievementDao.delete(a));

        assertThrows(NotFoundException.class, () -> achievementDao.findById(a.id()));
        assertTrue(userDao.findById(user.id()).achievements().isEmpty());       // ON DELETE CASCADE
    }

    @Test
    void deleteRejectsNullMissingIdAndUnknownId() {
        assertThrows(BadRequestException.class, () -> achievementDao.delete(null));
        assertThrows(BadRequestException.class, () -> achievementDao.delete(new Achievement(null, "A", "d", JSON)));
        assertThrows(NotFoundException.class, () -> achievementDao.delete(new Achievement(999L, "A", "d", JSON)));
    }
}
