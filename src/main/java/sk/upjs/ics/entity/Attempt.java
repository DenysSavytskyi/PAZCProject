package sk.upjs.ics.entity;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import lombok.With;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.OffsetDateTime;

@With
public record Attempt(
        Long id,
        @NotNull
        Long challengeId,
        Boolean isSuccessful,
        @PositiveOrZero
        Integer timeTakenSeconds,
        @NotNull
        OffsetDateTime attemptDate
) {
    public Attempt(Long id, Long challengeId, Boolean isSuccessful, Integer timeTakenSeconds, OffsetDateTime attemptDate){
        this.id = id;
        this.challengeId = challengeId;
        this.isSuccessful = isSuccessful;
        this.timeTakenSeconds = timeTakenSeconds;
        this.attemptDate = attemptDate;
    }

    public static Attempt fromResultSet(ResultSet rs, String prefix) throws SQLException {
        long id = rs.getLong(prefix + "id");
        if (rs.wasNull()) {
            return null;
        }
        return new Attempt(
                id,
                rs.getLong(prefix + "challenge_id"),
                rs.getObject(prefix + "is_successful", Boolean.class),
                rs.getObject(prefix + "time_taken_seconds", Integer.class),
                rs.getObject(prefix + "attempt_date", OffsetDateTime.class));
    }
}
