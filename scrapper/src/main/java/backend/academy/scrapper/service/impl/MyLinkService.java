package backend.academy.scrapper.service.impl;

import backend.academy.scrapper.dto.LinkResponse;
import backend.academy.scrapper.dto.ListLinksResponse;
import backend.academy.scrapper.exception.LinkAlreadyExistsException;
import backend.academy.scrapper.model.Link;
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
 */

@Service
@RequiredArgsConstructor
public class MyLinkService implements LinkService {
    private final LinkRepository repository;

    public void addChat(long chatId) {
        repository.addChat(chatId);
    }

    public void removeChat(long chatId) {
        repository.removeChat(chatId);
    }

    public List<Link> getLinks(long chatId) {
        return repository.getLinks(chatId);
    }

    public ListLinksResponse getListLinksResponse(long chatId) {
        List<Link> links = getLinks(chatId);
        List<LinkResponse> linkResponses = links.stream()
                .map(link -> new LinkResponse(link.id(), link.url(), link.tags(), link.filters()))
                .toList();
        return new ListLinksResponse(linkResponses, linkResponses.size());
    }

    public LinkResponse addLink(long chatId, Link link) {
        boolean addLink = repository.addLink(chatId, link);
        if (!addLink) {
            throw new LinkAlreadyExistsException("Ссылка уже существует: " + link.url());
        }

        return new LinkResponse(link.id(), link.url(), link.tags(), link.filters());
    }

    public LinkResponse removeLink(long chatId, String url) {
        Link link = repository.removeLink(chatId, url);
        if (link == null) {
            throw new LinkAlreadyExistsException("Ссылка не найдена: " + url);
        }

        return new LinkResponse(link.id(), link.url(), link.tags(), link.filters());
    }

    public List<Long> getChatIdsByLink(String url) {
        return repository.getChatIdsByLink(url);
    }

    public void updateLastUpdatedForLink(String url, LocalDateTime newLastUpdated) {
        repository.updateLastUpdatedForLink(url, newLastUpdated);
    }

    public List<Link> getAllLinks(int offset, int batchSize) {
        return repository.getAllLinks(offset, batchSize);
    }
}
