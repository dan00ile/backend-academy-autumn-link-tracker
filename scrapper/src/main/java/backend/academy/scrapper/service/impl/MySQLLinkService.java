package backend.academy.scrapper.service.impl;

import backend.academy.scrapper.entity.Link;
import backend.academy.scrapper.exception.LinkNotFoundException;
import backend.academy.scrapper.repository.LinkRepository;
import java.time.LocalDateTime;
import java.util.List;
import backend.academy.scrapper.service.LinkService;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.EmptyResultDataAccessException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.transaction.annotation.Transactional;

@RequiredArgsConstructor
public class MySQLLinkService implements LinkService {
    private final LinkRepository sqlLinkRepository;
    private final JdbcTemplate jdbcTemplate;

    @Override
    @Transactional
    public Link findOrCreateByUrl(String url, LocalDateTime lastUpdated) {
        try {
            Link existingLink = jdbcTemplate.queryForObject(
                "SELECT id, url, last_updated FROM links WHERE url = ?",
                (rs, rowNum) -> {
                    Link link = new Link();
                    link.id(rs.getLong("id"));
                    link.url(rs.getString("url"));
                    link.lastUpdated(rs.getTimestamp("last_updated").toLocalDateTime());
                    return link;
                },
                url
            );
            return existingLink;
        } catch (EmptyResultDataAccessException e) {
            Long linkId = jdbcTemplate.queryForObject(
                "INSERT INTO links (url, last_updated) VALUES (?, ?) RETURNING id",
                Long.class,
                url,
                lastUpdated
            );

            Link newLink = new Link();
            newLink.id(linkId);
            newLink.url(url);
            newLink.lastUpdated(lastUpdated);
            return newLink;
        }
    }

    @Override
    public Link findByUrl(String url) {
        try {
            return jdbcTemplate.queryForObject(
                "SELECT id, url, last_updated FROM links WHERE url = ?",
                (rs, rowNum) -> {
                    Link link = new Link();
                    link.id(rs.getLong("id"));
                    link.url(rs.getString("url"));
                    link.lastUpdated(rs.getTimestamp("last_updated").toLocalDateTime());
                    return link;
                },
                url
            );
        } catch (EmptyResultDataAccessException e) {
            throw new LinkNotFoundException("Ссылка не найдена: " + url);
        }
    }

    @Override
    @Transactional
    public void updateLastUpdatedForLink(String url, LocalDateTime newLastUpdated) {
        sqlLinkRepository.updateLastUpdatedForLink(url, newLastUpdated);
    }

    @Override
    public List<Link> getAllLinks(int offset, int batchSize) {
        return sqlLinkRepository.getAllLinks(offset, batchSize);
    }
}
