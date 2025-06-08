package backend.academy.scrapper.repository.impl;

import backend.academy.scrapper.dto.LinkDTO;
import backend.academy.scrapper.dto.LinkResponse;
import backend.academy.scrapper.entity.Link;
import backend.academy.scrapper.entity.Filter;
import backend.academy.scrapper.repository.LinkRepository;
import backend.academy.scrapper.repository.impl.mappers.SqlMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.EmptyResultDataAccessException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDateTime;
import java.util.List;

@Repository
@RequiredArgsConstructor
public class SqlLinkRepository implements LinkRepository {
    private final JdbcTemplate jdbcTemplate;
    private final SqlMapper mapper;

    @Override
    public void addChat(long chatId) {
        jdbcTemplate.update("INSERT INTO chats (id) VALUES (?) ON CONFLICT (id) DO NOTHING", chatId);
    }

    @Override
    public void removeChat(long chatId) {
        jdbcTemplate.update("DELETE FROM chat_link_tags WHERE chat_id = ?", chatId);
        jdbcTemplate.update("DELETE FROM chat_link_filters WHERE chat_id = ?", chatId);
        jdbcTemplate.update("DELETE FROM chat_links WHERE chat_id = ?", chatId);
        jdbcTemplate.update("DELETE FROM chat_tags WHERE chat_id = ?", chatId);
        jdbcTemplate.update("DELETE FROM chats WHERE id = ?", chatId);
    }

    @Override
    public boolean chatExists(long chatId) {
        Integer count = jdbcTemplate.queryForObject(
            "SELECT COUNT(*) FROM chats WHERE id = ?",
            Integer.class,
            chatId
        );
        return count != null && count > 0;
    }

    @Override
    public List<LinkResponse> getChatLinks(long chatId) {
        String sql = """
            SELECT cl.chat_id, cl.link_id, l.url, l.last_updated,
                   (SELECT ARRAY_AGG(t.name)
                    FROM chat_link_tags clt
                    JOIN tags t ON clt.tag_id = t.id
                    WHERE clt.chat_id = cl.chat_id AND clt.link_id = cl.link_id) AS tag_names,
                   (SELECT ARRAY_AGG(f.name)
                    FROM chat_link_filters clf
                    JOIN filters f ON clf.filter_id = f.id
                    WHERE clf.chat_id = cl.chat_id AND clf.link_id = cl.link_id) AS filter_names
            FROM chat_links cl
            JOIN links l ON cl.link_id = l.id
            WHERE cl.chat_id = ?
            """;
        return jdbcTemplate.query(sql, mapper::mapChatLink, chatId);
    }

    @Override
    public Long addLink(long chatId, LinkDTO link) {
        Long linkId;
        try {
            linkId = jdbcTemplate.queryForObject(
                "INSERT INTO links (url, last_updated) VALUES (?, ?) ON CONFLICT (url) DO UPDATE SET last_updated = EXCLUDED.last_updated RETURNING id",
                Long.class,
                link.url(),
                link.lastUpdated()
            );
        } catch (EmptyResultDataAccessException e) {
            linkId = jdbcTemplate.queryForObject(
                "SELECT id FROM links WHERE url = ?",
                Long.class,
                link.url()
            );
        }

        int rowsAffected = jdbcTemplate.update(
            "INSERT INTO chat_links (chat_id, link_id) VALUES (?, ?) ON CONFLICT DO NOTHING",
            chatId,
            linkId
        );

        if (rowsAffected == 0) {
            return -1L;
        }

        for (String tag : link.tags()) {
            Long tagId = jdbcTemplate.queryForObject(
                "INSERT INTO tags (name) VALUES (?) ON CONFLICT (name) DO UPDATE SET name = EXCLUDED.name RETURNING id",
                Long.class,
                tag
            );

            jdbcTemplate.update(
                "INSERT INTO chat_link_tags (chat_id, link_id, tag_id) VALUES (?, ?, ?) ON CONFLICT DO NOTHING",
                chatId,
                linkId,
                tagId
            );

            jdbcTemplate.update(
                "INSERT INTO chat_tags (chat_id, tag_id) VALUES (?, ?) ON CONFLICT DO NOTHING",
                chatId,
                tagId
            );
        }

        for (String filter : link.filters()) {
            Long filterId = jdbcTemplate.queryForObject(
                "INSERT INTO filters (name) VALUES (?) ON CONFLICT (name) DO UPDATE SET name = EXCLUDED.name RETURNING id",
                Long.class,
                filter
            );
            jdbcTemplate.update(
                "INSERT INTO chat_link_filters (chat_id, link_id, filter_id) VALUES (?, ?, ?) ON CONFLICT DO NOTHING",
                chatId,
                linkId,
                filterId
            );
        }

        return linkId;
    }

    @Override
    public void updateLastUpdatedForLink(String url, LocalDateTime newLastUpdated) {
        jdbcTemplate.update(
            "UPDATE links SET last_updated = ? WHERE url = ?",
            newLastUpdated,
            url
        );
    }

    @Override
    public LinkResponse removeLink(long chatId, String url) {
        String selectSql = """
                SELECT l.id, l.url,
                       (SELECT array_agg(t.name) FROM chat_link_tags clt JOIN tags t ON clt.tag_id = t.id WHERE clt.chat_id = ? AND clt.link_id = l.id) as tags,
                       (SELECT array_agg(f.name) FROM chat_link_filters clf JOIN filters f ON clf.filter_id = f.id WHERE clf.chat_id = ? AND clf.link_id = l.id) as filters
                FROM links l
                JOIN chat_links cl ON l.id = cl.link_id
                WHERE cl.chat_id = ? AND l.url = ?
            """;

        LinkResponse linkResponse;
        try {
            linkResponse = jdbcTemplate.queryForObject(
                selectSql,
                mapper::mapLinkResponse,
                chatId, chatId, chatId, url
            );
        } catch (EmptyResultDataAccessException e) {
            return null;
        }

        Long linkId = linkResponse != null ? linkResponse.id() : null;

        // Сначала удаляем связанные записи
        jdbcTemplate.update("DELETE FROM chat_link_tags WHERE chat_id = ? AND link_id = ?", chatId, linkId);
        jdbcTemplate.update("DELETE FROM chat_link_filters WHERE chat_id = ? AND link_id = ?", chatId, linkId);

        int rowsDeleted = jdbcTemplate.update(
            "DELETE FROM chat_links WHERE chat_id = ? AND link_id = ?",
            chatId, linkId
        );
        if (rowsDeleted == 0) {
            return null;
        }

        Integer count = jdbcTemplate.queryForObject(
            "SELECT COUNT(*) FROM chat_links WHERE link_id = ?",
            Integer.class,
            linkId
        );

        if (count == null || count == 0) {
            jdbcTemplate.update("DELETE FROM links WHERE id = ?", linkId);
        }

        return linkResponse;
    }

    @Override
    public List<Long> getChatIdsByLink(String url) {
        return jdbcTemplate.queryForList(
            "SELECT cl.chat_id FROM chat_links cl JOIN links l ON cl.link_id = l.id WHERE l.url = ?",
            Long.class,
            url
        );
    }

    @Override
    public List<Link> getAllLinks(int offset, int batchSize) {
        String sql = "SELECT * FROM links ORDER BY id LIMIT ? OFFSET ?";
        return jdbcTemplate.query(sql, mapper::mapLink, batchSize, offset);
    }

    @Override
    public Filter findOrCreateFilterByName(String name) {
        try {
            return jdbcTemplate.queryForObject(
                "SELECT id, name FROM filters WHERE name = ?",
                (rs, rowNum) -> {
                    Filter filter = new Filter();
                    filter.id(rs.getLong("id"));
                    filter.name(rs.getString("name"));
                    return filter;
                },
                name
            );
        } catch (EmptyResultDataAccessException e) {
            Long filterId = jdbcTemplate.queryForObject(
                "INSERT INTO filters (name) VALUES (?) RETURNING id",
                Long.class,
                name
            );

            Filter newFilter = new Filter();
            newFilter.id(filterId);
            newFilter.name(name);
            return newFilter;
        }
    }

    @Override
    public List<Filter> findOrCreateFiltersByNames(List<String> names) {
        return names.stream()
            .map(this::findOrCreateFilterByName)
            .toList();
    }
}
