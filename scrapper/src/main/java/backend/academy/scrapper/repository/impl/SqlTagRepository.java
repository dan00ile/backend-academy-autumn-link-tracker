package backend.academy.scrapper.repository.impl;

import backend.academy.scrapper.dto.TagDTO;
import backend.academy.scrapper.exception.TagAlreadyExistsException;
import backend.academy.scrapper.repository.impl.mappers.TagMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.dao.EmptyResultDataAccessException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;

@Component
@RequiredArgsConstructor
public class SqlTagRepository {
    private final JdbcTemplate jdbcTemplate;
    private final TagMapper mapper;

    public TagDTO createTag(String name) {
        try {
            Long tagId = jdbcTemplate.queryForObject(
                "INSERT INTO tags (name) VALUES (?) RETURNING id",
                Long.class,
                name
            );
            return new TagDTO(tagId, name);
        } catch (DataIntegrityViolationException e) {
            throw new TagAlreadyExistsException("Тег с именем " + name + " уже существует");
        }
    }

    public Optional<TagDTO> getTagById(Long id) {
        try {
            TagDTO tag = jdbcTemplate.queryForObject(
                "SELECT id, name FROM tags WHERE id = ?",
                mapper::tag,
                id
            );
            return Optional.of(tag);
        } catch (EmptyResultDataAccessException e) {
            return Optional.empty();
        }
    }

    public Optional<TagDTO> getTagByName(String name) {
        try {
            TagDTO tag = jdbcTemplate.queryForObject(
                "SELECT id, name FROM tags WHERE name = ?",
                mapper::tag,
                name
            );
            return Optional.of(tag);
        } catch (EmptyResultDataAccessException e) {
            return Optional.empty();
        }
    }

    public List<TagDTO> getAllTags() {
        return jdbcTemplate.query(
            "SELECT id, name FROM tags ORDER BY name",
            mapper::tag
        );
    }

    public void deleteTag(Long id) {
        jdbcTemplate.update("DELETE FROM chat_tags WHERE tag_id = ?", id);
        jdbcTemplate.update("DELETE FROM chat_link_tags WHERE tag_id = ?", id);
        jdbcTemplate.update("DELETE FROM tags WHERE id = ?", id);
    }

    public void addTagToChat(Long chatId, Long tagId) {
        jdbcTemplate.update(
            "INSERT INTO chat_tags (chat_id, tag_id) VALUES (?, ?) ON CONFLICT DO NOTHING",
            chatId, tagId
        );
    }

    public boolean removeTagFromChat(Long chatId, Long tagId) {
        int rowsAffected = jdbcTemplate.update(
            "DELETE FROM chat_tags WHERE chat_id = ? AND tag_id = ?",
            chatId, tagId
        );
        return rowsAffected > 0;
    }

    public void removeTagFromChatLinks(Long chatId, Long tagId) {
        jdbcTemplate.update(
            "DELETE FROM chat_link_tags WHERE chat_id = ? AND tag_id = ?",
            chatId, tagId
        );
    }

    public List<TagDTO> getTagsForChat(Long chatId) {
        return jdbcTemplate.query(
            """
                SELECT t.id, t.name
                FROM tags t
                JOIN chat_tags ct ON t.id = ct.tag_id
                WHERE ct.chat_id = ?
                ORDER BY t.name
            """,
            mapper::tag,
            chatId
        );
    }

    public void addTagToLink(Long chatId, Long linkId, Long tagId) {
        jdbcTemplate.update(
            "INSERT INTO chat_link_tags (chat_id, link_id, tag_id) VALUES (?, ?, ?) ON CONFLICT DO NOTHING",
            chatId, linkId, tagId
        );
    }

    public void removeTagFromLink(Long chatId, Long linkId, Long tagId) {
        jdbcTemplate.update(
            "DELETE FROM chat_link_tags WHERE chat_id = ? AND link_id = ? AND tag_id = ?",
            chatId, linkId, tagId
        );
    }

    public List<TagDTO> getTagsForLink(Long chatId, Long linkId) {
        return jdbcTemplate.query(
            """
                SELECT t.id, t.name
                FROM tags t
                JOIN chat_link_tags clt ON t.id = clt.tag_id
                WHERE clt.chat_id = ? AND clt.link_id = ?
                ORDER BY t.name
            """,
            mapper::tag,
            chatId, linkId
        );
    }

    public List<TagDTO> getAvailableTagsForLink(Long chatId, Long linkId) {
        return jdbcTemplate.query(
            """
                SELECT t.id, t.name
                FROM tags t
                JOIN chat_tags ct ON t.id = ct.tag_id
                WHERE ct.chat_id = ?
                AND NOT EXISTS (
                    SELECT 1 FROM chat_link_tags clt
                    WHERE clt.chat_id = ? AND clt.link_id = ? AND clt.tag_id = t.id
                )
                ORDER BY t.name
            """,
            mapper::tag,
            chatId, chatId, linkId
        );
    }
    public boolean chatNotExist(Long chatId) {
        Integer count = jdbcTemplate.queryForObject(
            "SELECT COUNT(*) FROM chats WHERE id = ?",
            Integer.class,
            chatId
        );

        return count == null || count <= 0;
    }

    public boolean tagNotExist(Long tagId) {
        Boolean exists = jdbcTemplate.queryForObject(
            "SELECT EXISTS (SELECT 1 FROM tags WHERE id = ?)",
            Boolean.class,
            tagId
        );

        return exists == null || !exists;
    }

    public boolean chatLinkNotExist(Long chatId, Long linkId) {
        Integer count = jdbcTemplate.queryForObject(
            "SELECT COUNT(*) FROM chat_links WHERE chat_id = ? AND link_id = ?",
            Integer.class,
            chatId, linkId
        );

        return count == null || count <= 0;
    }
}
