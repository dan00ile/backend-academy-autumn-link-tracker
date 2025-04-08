package backend.academy.scrapper.repository.impl.mappers;

import backend.academy.scrapper.model.Link;
import org.springframework.stereotype.Component;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.List;

@Component
public class SqlMapper {
    public Link mapLink(ResultSet rs, int rowNum) throws SQLException {
        long id = rs.getLong("id");
        String url = rs.getString("url");
        LocalDateTime lastUpdated = rs.getTimestamp("last_updated") != null
            ? rs.getTimestamp("last_updated").toLocalDateTime()
            : null;
        String[] tags = rs.getArray("tags") != null ? (String[]) rs.getArray("tags").getArray() : new String[0];
        String[] filters = rs.getArray("filters") != null ? (String[]) rs.getArray("filters").getArray() : new String[0];
        return new Link(id, url, List.of(tags), List.of(filters), lastUpdated);
    }

    public Link mapLinkSimple(ResultSet rs, int rowNum) throws SQLException {
        long id = rs.getLong("id");
        String url = rs.getString("url");
        LocalDateTime lastUpdated = rs.getTimestamp("last_updated") != null
            ? rs.getTimestamp("last_updated").toLocalDateTime()
            : null;
        return new Link(id, url, List.of(), List.of(), lastUpdated);
    }
}
