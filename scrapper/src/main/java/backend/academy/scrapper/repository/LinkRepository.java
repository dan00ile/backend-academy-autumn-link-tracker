package backend.academy.scrapper.repository;

import backend.academy.scrapper.dto.LinkDTO;
import backend.academy.scrapper.dto.LinkResponse;
import backend.academy.scrapper.entity.Filter;
import backend.academy.scrapper.entity.Link;
import java.time.LocalDateTime;
import java.util.List;

public interface LinkRepository {
    void addChat(long chatId);

    void removeChat(long chatId);

    boolean chatExists(long chatId);

    Long addLink(long chatId, LinkDTO link);

    LinkResponse removeLink(long chatId, String url);

    List<LinkResponse> getChatLinks(long chatId);

    List<Long> getChatIdsByLink(String url);

    void updateLastUpdatedForLink(String url, LocalDateTime newLastUpdated);

    List<Link> getAllLinks(int offset, int batchSize);

    Filter findOrCreateFilterByName(String name);

    List<Filter> findOrCreateFiltersByNames(List<String> names);
}
