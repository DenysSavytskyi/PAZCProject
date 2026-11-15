package sk.upjs.ics.entity;

import com.fasterxml.jackson.databind.util.JSONPObject;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.With;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Objects;

@With
public record Achievement(
        Long id,
        @NotNull
        @NotEmpty
        @Size(max = 30)
        String name,
        String text,
        @NotNull
        @NotEmpty
        String criteria
) {
    public Achievement(Long id, String name, String text, String criteria) {
        this.id = id;
        this.name = name;
        this.text = text;
        this.criteria = criteria;
    }

    public static Achievement fromResultSet(ResultSet rs, String prefix) throws SQLException {
        long id = rs.getLong(prefix + "id");
        if (rs.wasNull()) {
            return null;
        }
        return new Achievement(
                id,
                rs.getString(prefix + "name"),
                rs.getString(prefix + "text"),
                rs.getString(prefix + "criteria"));
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        return o instanceof Achievement other && id != null && id.equals(other.id);
    }

    @Override
    public int hashCode() {
        return Objects.hashCode(id);
    }
}
