package sk.upjs.ics.entity;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.With;

import java.sql.ResultSet;
import java.sql.SQLException;

@With
public record Algorithm(
        Long id,
        @NotNull
        @NotEmpty
        @Size(max = 30)
        String name,
        @NotNull
        AlgorithmType type
) {
    public Algorithm(Long id, String name, AlgorithmType type) {
        this.id = id;
        this.name = name;
        this.type = type;
    }

    public static Algorithm fromResultSet(ResultSet rs, String prefix) throws SQLException {
        long id = rs.getLong(prefix + "id");
        if (rs.wasNull()) {
            return null;
        }
        return new Algorithm(
                id,
                rs.getString(prefix + "name"),
                AlgorithmType.valueOf(rs.getString(prefix + "type"))
        );
    }
}
