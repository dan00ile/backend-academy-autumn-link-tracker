package backend.academy.scrapper.service;

import backend.academy.scrapper.entity.Link;
import java.time.LocalDateTime;
import java.util.List;

public interface LinkService {
    Link findOrCreateByUrl(String url, LocalDateTime lastUpdated);

    Link findByUrl(String url);

    void updateLastUpdatedForLink(String url, LocalDateTime newLastUpdated);

    List<Link> getAllLinks(int offset, int batchSize);
}
