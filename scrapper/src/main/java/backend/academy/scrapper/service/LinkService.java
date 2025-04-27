package backend.academy.scrapper.service;

import backend.academy.scrapper.dto.LinkDTO;
import backend.academy.scrapper.dto.LinkResponse;
import backend.academy.scrapper.dto.ListLinksResponse;
import backend.academy.scrapper.entity.Link;
import java.time.LocalDateTime;
import java.util.List;

public interface LinkService {
    void addChat(long chatId);

    void removeChat(long chatId);

    ListLinksResponse getListLinksResponse(long chatId);

    LinkResponse addLink(long chatId, LinkDTO link);

    LinkResponse removeLink(long chatId, String url);

    List<Long> getChatIdsByLink(String url);

    void updateLastUpdatedForLink(String url, LocalDateTime newLastUpdated);

    List<Link> getAllLinks(int offset, int batchSize);
}
