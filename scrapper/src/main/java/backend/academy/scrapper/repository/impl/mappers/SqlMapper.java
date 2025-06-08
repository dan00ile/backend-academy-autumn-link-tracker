package backend.academy.scrapper.repository.impl.mappers;

import static backend.academy.scrapper.repository.impl.mappers.SqlColumns.*;

import backend.academy.scrapper.dto.LinkResponse;
import backend.academy.scrapper.dto.RemovedLinkDTO;
import backend.academy.scrapper.entity.Link;
import java.sql.Array;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import org.springframework.stereotype.Component;

@Component
public class SqlMapper {
    public Link mapLink(ResultSet rs, int rowNum) throws SQLException {
        long id = rs.getLong(ID);
        String url = rs.getString(URL);
        LocalDateTime lastUpdated = rs.getTimestamp(LAST_UPDATED) != null
                ? rs.getTimestamp(LAST_UPDATED).toLocalDateTime()
                : null;

        return new Link(id, url, lastUpdated);
    }

    public LinkResponse mapChatLink(ResultSet rs, int rowNum) throws SQLException {
        Long linkId = rs.getLong(LINK_ID);
        String url = rs.getString(URL);

        List<String> tags = extractArray(rs, TAG_NAMES);
        List<String> filters = extractArray(rs, FILTER_NAMES);

        return new LinkResponse(linkId, url, tags, filters);
    }

    public LinkResponse mapLinkResponse(ResultSet rs, int rowNum) throws SQLException {
        Long id = rs.getLong(ID);
        String url = rs.getString(URL);
        List<String> tags = extractArray(rs, TAGS);
        List<String> filters = extractArray(rs, FILTERS);
        return new LinkResponse(id, url, tags, filters);
    }

    public RemovedLinkDTO mapLinkSimple(ResultSet rs, int rowNum) throws SQLException {
        String url = rs.getString(URL);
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
