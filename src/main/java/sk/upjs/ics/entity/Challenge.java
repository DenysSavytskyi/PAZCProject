package sk.upjs.ics.entity;

import jakarta.validation.constraints.*;
import lombok.With;

import java.sql.ResultSet;
import java.sql.SQLException;

@With
public record Challenge (
        Long id,
        @NotNull
        Long algorithmId,
        @NotNull
        @NotEmpty
        String cipherText,
        @NotNull
        @NotEmpty
        String plainText,
        @NotNull
        @Min(1)
        @Max(5)
        Integer difficultyLevel,
        @NotNull
        @PositiveOrZero
        Integer rewardPoints
) {
    public Challenge(Long id, Long algorithmId, String cipherText, String plainText, Integer difficultyLevel, Integer rewardPoints) {
        this.id = id;
        this.algorithmId = algorithmId;
        this.cipherText = cipherText;
        this.plainText = plainText;
        this.difficultyLevel = difficultyLevel;
        this.rewardPoints = rewardPoints;
    }

    public static Challenge fromResultSet(ResultSet rs, String prefix) throws SQLException {
        long id = rs.getLong(prefix + "id");
        if (rs.wasNull()) {
            return null;
        }
        return new Challenge(
                id,
                rs.getObject(prefix + "algorithm_id", Long.class),
                rs.getString(prefix + "cipher_text"),
                rs.getString(prefix + "plain_text"),
                rs.getInt(prefix + "difficulty_level"),
                rs.getInt(prefix + "reward_points"));
    }
}
