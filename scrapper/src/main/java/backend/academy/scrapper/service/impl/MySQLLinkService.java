package backend.academy.scrapper.service.impl;

import backend.academy.scrapper.dto.LinkDTO;
import backend.academy.scrapper.dto.LinkResponse;
import backend.academy.scrapper.dto.ListLinksResponse;
import backend.academy.scrapper.entity.Link;
import backend.academy.scrapper.exception.LinkAlreadyExistsException;
import backend.academy.scrapper.repository.LinkRepository;
import java.time.LocalDateTime;
import java.util.List;
import backend.academy.scrapper.service.LinkService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

/*
У нас в домашке есть строчка:
Реализуйте 2 способа работы с БД: "голый" SQL и ORM.
Например, у вас есть LinkService, тогда у него будет 2 имплементации:
OrmLinkService и SqlLinkService.
Я же правильно понимаю, что всё-таки это должно быть в репозиториях, а сервис один?
Наверное всё-таки неправильно и поэтому будет у меня и две имплементации сервиса, и репозитории.
 */

@RequiredArgsConstructor
public class MySQLLinkService implements LinkService {
    private final LinkRepository sqlLinkRepository;

    public void addChat(long chatId) {
        sqlLinkRepository.addChat(chatId);
    }

    public void removeChat(long chatId) {
        sqlLinkRepository.removeChat(chatId);
    }

    public ListLinksResponse getListLinksResponse(long chatId) {
        List<LinkResponse> links = sqlLinkRepository.getChatLinks(chatId);

        return new ListLinksResponse(links, links.size());
    }

    public LinkResponse addLink(long chatId, LinkDTO link) {
        Long addLink = sqlLinkRepository.addLink(chatId, link);
        if (addLink == -1) {
            throw new LinkAlreadyExistsException("Ссылка уже существует: " + link.url());
        }

        return new LinkResponse(addLink, link.url(), link.tags(), link.filters());
    }

    public LinkResponse removeLink(long chatId, String url) {
        LinkResponse link = sqlLinkRepository.removeLink(chatId, url);
        if (link == null) {
            throw new LinkAlreadyExistsException("Ссылка не найдена: " + url);
        }

        return link;
    }

    public List<Long> getChatIdsByLink(String url) {
        return sqlLinkRepository.getChatIdsByLink(url);
    }

    public void updateLastUpdatedForLink(String url, LocalDateTime newLastUpdated) {
        sqlLinkRepository.updateLastUpdatedForLink(url, newLastUpdated);
    }

    public List<Link> getAllLinks(int offset, int batchSize) {
        return sqlLinkRepository.getAllLinks(offset, batchSize);
    }
}
