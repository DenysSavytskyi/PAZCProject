package sk.upjs.ics.entity;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import lombok.With;

import java.sql.ResultSet;
import java.sql.SQLException;

@With
public record Hint(
        Long id,
        @NotNull
        Long challengeId,
        @NotNull
        @NotEmpty
        String hintText,
        @NotNull
        @PositiveOrZero
        Integer costPoints
) {
    public Hint(Long id, Long challengeId, String hintText, Integer costPoints) {
        this.id = id;
        this.challengeId = challengeId;
        this.hintText = hintText;
        this.costPoints = costPoints;
    }

    public static Hint fromResultSet(ResultSet rs, String prefix) throws SQLException {
        long id = rs.getLong(prefix + "id");
        if (rs.wasNull()) {
            return null;
        }
        return new Hint(
                id,
                rs.getLong(prefix + "challenge_id"),
                rs.getString(prefix + "hint_text"),
                rs.getInt(prefix + "cost_points"));
    }
}
