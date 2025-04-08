package backend.academy.scrapper.repository;

import backend.academy.scrapper.model.Link;
import java.time.LocalDateTime;
import java.util.List;

public interface LinkRepository {
    void addChat(long chatId);

    void removeChat(long chatId);

    boolean addLink(long chatId, Link link);

    Link removeLink(long chatId, String url);

    List<Link> getLinks(long chatId);

    List<Long> getChatIdsByLink(String url);

    void updateLastUpdatedForLink(String url, LocalDateTime newLastUpdated);

    List<Link> getAllLinks(int offset, int batchSize);
}
