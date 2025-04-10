package backend.academy.scrapper.repository.impl;

import backend.academy.scrapper.model.Link;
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
        jdbcTemplate.update("DELETE FROM chat_links WHERE chat_id = ?", chatId);
        jdbcTemplate.update("DELETE FROM chats WHERE id = ?", chatId);
    }


    @Override
    public List<Link> getLinks(long chatId) {
        String sql = """
            SELECT l.id, l.url, l.last_updated,
                   (SELECT array_agg(t.name) FROM link_tags lt JOIN tags t ON lt.tag_id = t.id WHERE lt.link_id = l.id) as tags,
                   (SELECT array_agg(f.name) FROM link_filters lf JOIN filters f ON lf.filter_id = f.id WHERE lf.link_id = l.id) as filters
            FROM chat_links cl
            JOIN links l ON cl.link_id = l.id
            WHERE cl.chat_id = ?
        """;
        return jdbcTemplate.query(sql, mapper::mapLink, chatId);
    }


    @Override
    @Transactional
    public boolean addLink(long chatId, Link link) {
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
            return false;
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

        return true;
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
    public Link removeLink(long chatId, String url) {
        Integer linkId;
        try {
            linkId = jdbcTemplate.queryForObject(
                "SELECT id FROM links WHERE url = ?",
                Integer.class,
                url
            );
        } catch (EmptyResultDataAccessException e) {
            return null;
        }

        int rowsDeleted = jdbcTemplate.update(
            "DELETE FROM chat_links WHERE chat_id = ? AND link_id = ?",
            chatId,
            linkId
        );
        if (rowsDeleted == 0) {
            return null;
        }

        int count = jdbcTemplate.queryForObject(
            "SELECT COUNT(*) FROM chat_links WHERE link_id = ?",
            Integer.class,
            linkId
        );

        if (count == 0) {
            jdbcTemplate.update("DELETE FROM link_tags WHERE link_id = ?", linkId);
            jdbcTemplate.update("DELETE FROM link_filters WHERE link_id = ?", linkId);
            jdbcTemplate.update("DELETE FROM links WHERE id = ?", linkId);
            return new Link(linkId, url, List.of(), List.of(), null);
        }

        return jdbcTemplate.queryForObject(
            "SELECT id, url, last_updated FROM links WHERE id = ?",
            mapper::mapLinkSimple,
            linkId
        );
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
}
