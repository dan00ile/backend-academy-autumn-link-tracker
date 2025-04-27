package backend.academy.scrapper.repository.impl.mappers;

import backend.academy.scrapper.dto.LinkResponse;
import backend.academy.scrapper.dto.RemovedLinkDTO;
import backend.academy.scrapper.entity.Link;
import org.springframework.stereotype.Component;
import java.sql.Array;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

@Component
public class SqlMapper {
    public Link mapLink(ResultSet rs, int rowNum) throws SQLException {
        long id = rs.getLong("id");
        String url = rs.getString("url");
        LocalDateTime lastUpdated = rs.getTimestamp("last_updated") != null
            ? rs.getTimestamp("last_updated").toLocalDateTime()
            : null;

        return new Link(id, url, lastUpdated);
    }

    public LinkResponse mapChatLink(ResultSet rs, int rowNum) throws SQLException {
        Long chatId = rs.getLong("chat_id");

        String url = rs.getString("url");

        List<String> tags = extractArray(rs, "tags");
        List<String> filters = extractArray(rs, "filters");

        return new LinkResponse(chatId, url, tags, filters);
    }

    public LinkResponse mapLinkResponse(ResultSet rs, int rowNum) throws SQLException {
        Long id = rs.getLong("id");
        String url = rs.getString("url");
        List<String> tags = Arrays.asList((String[]) rs.getArray("tags").getArray());
        List<String> filters = Arrays.asList((String[]) rs.getArray("filters").getArray());
        return new LinkResponse(id, url, tags, filters);
    }

    public RemovedLinkDTO mapLinkSimple(ResultSet rs, int rowNum) throws SQLException {
        String url = rs.getString("url");
        return new RemovedLinkDTO(url);
    }

    private List<String> extractArray(ResultSet rs, String columnName) throws SQLException {
        Array array = rs.getArray(columnName);
        if (array == null) {
            return Collections.emptyList();
        }
        String[] values = (String[]) array.getArray();
        return values != null ? Arrays.asList(values) : Collections.emptyList();
    }
}
