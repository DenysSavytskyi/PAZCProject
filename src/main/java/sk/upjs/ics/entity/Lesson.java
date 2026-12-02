package sk.upjs.ics.entity;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.With;

import java.sql.ResultSet;
import java.sql.SQLException;

@With
public record Lesson (
        Long id,
        Long algorithmId,
        @NotNull
        @Size(max = 30)
        String title,
        String contentText
){
    public Lesson(Long id, Long algorithmId, String title, String contentText) {
        this.id = id;
        this.algorithmId = algorithmId;
        this.title = title;
        this.contentText = contentText;
    }

    public static Lesson fromResultSet(ResultSet rs, String prefix) throws SQLException {
        long id = rs.getLong(prefix + "id");
        if (rs.wasNull()) {
            return null;
        }
        return new Lesson(
                id,
                rs.getObject(prefix + "algorithm_id", Long.class),
                rs.getString(prefix + "title"),
                rs.getString(prefix + "content_text"));
    }
}
