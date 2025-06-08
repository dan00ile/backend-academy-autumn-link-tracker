package backend.academy.scrapper.service;

import backend.academy.scrapper.dto.LinkDTO;
import backend.academy.scrapper.dto.LinkResponse;
import backend.academy.scrapper.dto.ListLinksResponse;
import java.util.List;

public interface ChatLinkService {
    ListLinksResponse getListLinksResponse(long chatId);

    LinkResponse addLink(long chatId, LinkDTO link);

    LinkResponse removeLink(long chatId, String url);

    List<Long> getChatIdsByLink(String url);
}
