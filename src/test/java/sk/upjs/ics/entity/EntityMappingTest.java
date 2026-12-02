package sk.upjs.ics.entity;

import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

import java.sql.ResultSet;
import java.time.OffsetDateTime;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.when;

class EntityMappingTest {

    @Test
    void mapsAchievementFromResultSet() throws Exception {
        try (ResultSet rs = mockResultSet(Map.of(
                "ach_id", 7L,
                "ach_name", "First Steps",
                "ach_description", "Complete your first challenge",
                "ach_criteria", "FirstChallengeCompleted"
        ))) {
            var achievement = Achievement.fromResultSet(rs, "ach_");
            assertNotNull(achievement);
            assertAll(
                    () -> assertEquals(7L, achievement.id()),
                    () -> assertEquals("First Steps", achievement.name()),
                    () -> assertEquals("Complete your first challenge", achievement.description()),
                    () -> assertEquals("FirstChallengeCompleted", achievement.criteria())
            );
        }
    }

    @Test
    void mapsAlgorithmFromResultSet() throws Exception {
        try (ResultSet rs = mockResultSet(Map.of(
                "a_id", 1L,
                "a_name", "Caesar",
                "a_type", "SUBSTITUTION"
        ))) {
            var algorithm = Algorithm.fromResultSet(rs, "a_");
            assertNotNull(algorithm);
            assertAll(
                    () -> assertEquals(1L, algorithm.id()),
                    () -> assertEquals("Caesar", algorithm.name()),
                    () -> assertEquals(AlgorithmType.SUBSTITUTION, algorithm.type())
            );
        }
    }

    @Test
    void mapsAttemptFromResultSet() throws Exception {
        var attemptDate = OffsetDateTime.parse("2026-01-15T10:30:00Z");
        try (ResultSet rs = mockResultSet(Map.of(
                "att_id", 10L,
                "att_challenge_id", 3L,
                "att_is_successful", true,
                "att_time_taken_seconds", 45,
                "att_attempt_date", attemptDate
        ))) {
            var attempt = Attempt.fromResultSet(rs, "att_");
            assertNotNull(attempt);
            assertAll(
                    () -> assertEquals(10L, attempt.id()),
                    () -> assertEquals(3L, attempt.challengeId()),
                    () -> assertEquals(true, attempt.isSuccessful()),
                    () -> assertEquals(45, attempt.timeTakenSeconds()),
                    () -> assertEquals(attemptDate, attempt.attemptDate())
            );
        }
    }

    @Test
    void mapsChallengeFromResultSet() throws Exception {
        try (ResultSet rs = mockResultSet(Map.of(
                "c_id", 3L,
                "c_algorithm_id", 1L,
                "c_cipher_text", "XYZ",
                "c_plain_text", "ABC",
                "c_difficulty_level", 2,
                "c_reward_points", 100
        ))) {
            var challenge = Challenge.fromResultSet(rs, "c_");
            assertNotNull(challenge);
            assertAll(
                    () -> assertEquals(3L, challenge.id()),
                    () -> assertEquals(1L, challenge.algorithmId()),
                    () -> assertEquals("XYZ", challenge.cipherText()),
                    () -> assertEquals("ABC", challenge.plainText()),
                    () -> assertEquals(2, challenge.difficultyLevel()),
                    () -> assertEquals(100, challenge.rewardPoints())
            );
        }
    }

    @Test
    void mapsHintFromResultSet() throws Exception {
        try (ResultSet rs = mockResultSet(Map.of(
                "h_id", 5L,
                "h_challenge_id", 3L,
                "h_hint_text", "Shift each letter by 3 positions",
                "h_cost_points", 15
        ))) {
            var hint = Hint.fromResultSet(rs, "h_");
            assertNotNull(hint);
            assertAll(
                    () -> assertEquals(5L, hint.id()),
                    () -> assertEquals(3L, hint.challengeId()),
                    () -> assertEquals("Shift each letter by 3 positions", hint.hintText()),
                    () -> assertEquals(15, hint.costPoints())
            );
        }
    }

    @Test
    void mapsLessonFromResultSet() throws Exception {
        try (ResultSet rs = mockResultSet(Map.of(
                "l_id", 2L,
                "l_algorithm_id", 1L,
                "l_title", "Introduction to Cryptography",
                "l_content_text", "This is the content of the lesson."
        ))) {
            var lesson = Lesson.fromResultSet(rs, "l_");
            assertNotNull(lesson);
            assertAll(
                    () -> assertEquals(2L, lesson.id()),
                    () -> assertEquals(1L, lesson.algorithmId()),
                    () -> assertEquals("Introduction to Cryptography", lesson.title()),
                    () -> assertEquals("This is the content of the lesson.", lesson.contentText())
            );
        }
    }

    @Test
    void mapsUserFromResultSet() throws Exception {
        var createdAt = OffsetDateTime.parse("2026-01-01T00:00:00Z");
        try (ResultSet rs = mockResultSet(Map.of(
                "u_id", 4L,
                "u_username", "john_doe",
                "u_password_hash", "saltHex:hashHex",
                "u_total_score", 250,
                "u_created_at", createdAt,
                "u_is_admin", false
        ))) {
            var user = User.fromResultSet(rs, "u_");
            assertNotNull(user);
            assertAll(
                    () -> assertEquals(4L, user.id()),
                    () -> assertTrue(user.achievements().isEmpty()),
                    () -> assertTrue(user.attempts().isEmpty()),
                    () -> assertEquals("john_doe", user.username()),
                    () -> assertEquals("saltHex:hashHex", user.passwordHash()),
                    () -> assertEquals(250, user.totalScore()),
                    () -> assertEquals(createdAt, user.createdAt()),
                    () -> assertEquals(false, user.isAdmin())
            );
        }
    }

    private ResultSet mockResultSet(Map<String, Object> columns) throws Exception {
        ResultSet rs = Mockito.mock(ResultSet.class);
        when(rs.wasNull()).thenReturn(false);

        for (var entry : columns.entrySet()) {
            String columnName = entry.getKey();
            Object value = entry.getValue();

            when(rs.getObject(columnName)).thenReturn(value);
            if (value instanceof String s) {
                when(rs.getString(columnName)).thenReturn(s);
                when(rs.getObject(columnName, String.class)).thenReturn(s);
            } else if (value instanceof Integer i) {
                when(rs.getInt(columnName)).thenReturn(i);
                when(rs.getObject(columnName, Integer.class)).thenReturn(i);
            } else if (value instanceof Long l) {
                when(rs.getLong(columnName)).thenReturn(l);
                when(rs.getObject(columnName, Long.class)).thenReturn(l);
            } else if (value instanceof Boolean b) {
                when(rs.getBoolean(columnName)).thenReturn(b);
                when(rs.getObject(columnName, Boolean.class)).thenReturn(b);
            } else if (value instanceof OffsetDateTime odt) {
                when(rs.getObject(columnName, OffsetDateTime.class)).thenReturn(odt);
            }
        }
        return rs;
    }
}