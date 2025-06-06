package backend.academy.scrapper.service.impl;

import backend.academy.scrapper.dto.LinkDTO;
import backend.academy.scrapper.dto.LinkResponse;
import backend.academy.scrapper.dto.ListLinksResponse;
import backend.academy.scrapper.exception.LinkAlreadyExistsException;
import backend.academy.scrapper.repository.LinkRepository;
import backend.academy.scrapper.service.ChatLinkService;
import backend.academy.scrapper.service.ChatService;
import backend.academy.scrapper.service.FilterService;
import backend.academy.scrapper.service.LinkService;
import backend.academy.scrapper.service.TagService;
import lombok.RequiredArgsConstructor;
import java.util.List;

@RequiredArgsConstructor
public class SqlChatLinkService implements ChatLinkService {
    private final LinkRepository sqlLinkRepository;
    private final LinkService linkService;
    private final TagService tagService;
    private final FilterService filterService;
    private final ChatService chatService;

    @Override
    public ListLinksResponse getListLinksResponse(long chatId) {
        List<LinkResponse> links = sqlLinkRepository.getChatLinks(chatId);
        return new ListLinksResponse(links, links.size());
    }

    @Override
    public LinkResponse addLink(long chatId, LinkDTO link) {
        Long addLink = sqlLinkRepository.addLink(chatId, link);
        if (addLink == -1) {
            throw new LinkAlreadyExistsException("Ссылка уже существует: " + link.url());
        }

        return new LinkResponse(addLink, link.url(), link.tags(), link.filters());
    }

    @Override
    public LinkResponse removeLink(long chatId, String url) {
        LinkResponse link = sqlLinkRepository.removeLink(chatId, url);
        if (link == null) {
            throw new LinkAlreadyExistsException("Ссылка не найдена: " + url);
        }

        return link;
    }

    @Override
    public List<Long> getChatIdsByLink(String url) {
        return sqlLinkRepository.getChatIdsByLink(url);
    }
} 