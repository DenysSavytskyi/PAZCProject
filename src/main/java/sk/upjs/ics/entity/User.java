package sk.upjs.ics.entity;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.With;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.OffsetDateTime;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@With
public record User(
        Long id,
        Map<Achievement, OffsetDateTime> achievements,
        List<Attempt> attempts,
        @NotNull
        @NotEmpty
        @Size(min = 3, max = 30)
        String username,
        @NotNull
        @NotEmpty
        @Size(max = 128)                                        // PBKDF2 "saltHex:hashHex" has 97 characters
        String passwordHash,
        @NotNull
        @Min(0)
        Integer totalScore,
        @NotNull
        OffsetDateTime createdAt,
        @NotNull
        Boolean isAdmin
) {
    public User(Long id, Map<Achievement, OffsetDateTime> achievements, List<Attempt> attempts, String username, String passwordHash, Integer totalScore, OffsetDateTime createdAt, Boolean isAdmin) {
        this.id = id;
        this.achievements = (achievements == null) ? Map.of() : Collections.unmodifiableMap(new LinkedHashMap<>(achievements));
        this.attempts = (attempts == null) ? List.of() : List.copyOf(attempts);
        this.username = username;
        this.passwordHash = passwordHash;
        this.totalScore = totalScore;
        this.createdAt = createdAt;
        this.isAdmin = isAdmin;
    }

    public boolean hasAchievement(Achievement achievement) {
        return achievement != null && achievements.containsKey(achievement);
    }

    @Override
    @NotNull
    public String toString() {
        return "User[id=" + id + ", username=" + username + ", totalScore=" + totalScore
                + ", isAdmin=" + isAdmin + ", achievements=" + achievements.size()
                + ", attempts=" + attempts.size() + "]";
    }

    public static User fromResultSet(ResultSet rs, String prefix) throws SQLException {
        long id = rs.getLong(prefix + "id");
        if (rs.wasNull()) {
            return null;
        }
        return new User(
                id,
                null,
                null,
                rs.getString(prefix + "username"),
                rs.getString(prefix + "password_hash"),
                rs.getInt(prefix + "total_score"),
                rs.getObject(prefix + "created_at", OffsetDateTime.class),
                rs.getBoolean(prefix + "is_admin"));
    }

}
