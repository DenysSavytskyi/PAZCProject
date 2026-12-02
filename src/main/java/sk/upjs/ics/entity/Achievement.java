package sk.upjs.ics.entity;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.With;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Objects;

@JsonInclude(JsonInclude.Include.NON_NULL)
@With
public record Achievement(
        Long id,
        @NotNull
        @NotEmpty
        @Size(max = 30)
        String name,
        String description,
        @NotNull
        @NotEmpty
        String criteria
) {
    private static final ObjectMapper OBJECT_MAPPER = new ObjectMapper();

    public Achievement(Long id, String name, String description, String criteria) {
        this.id = id;
        this.name = name;
        this.description = description;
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
                rs.getString(prefix + "description"),
                rs.getString(prefix + "criteria"));
    }

    public static String toJson(Object object) {
        try {
            return OBJECT_MAPPER.writeValueAsString(object);
        } catch (JsonProcessingException e) {
            throw new RuntimeException("Failed to serialize object to JSON", e);
        }
    }

    public static <T> T fromJson(String json, Class<T> c) {
        try {
            return OBJECT_MAPPER.readValue(json, c);
        } catch (JsonProcessingException e) {
            throw new RuntimeException("Failed to deserialize JSON to object", e);
        }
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
