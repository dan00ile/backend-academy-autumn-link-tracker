package backend.academy.scrapper.service;

import backend.academy.scrapper.dto.LinkResponse;
import backend.academy.scrapper.dto.ListLinksResponse;
import backend.academy.scrapper.exception.LinkAlreadyExistsException;
import backend.academy.scrapper.model.Link;
import backend.academy.scrapper.repository.LinkRepository;
import backend.academy.scrapper.repository.impl.InMemoryLinkRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import java.util.List;
import java.util.Map;
import java.util.Set;

@Service
@RequiredArgsConstructor
public class LinkService {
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

    public Map<Long, Set<Link>> getLinksByChats() {
        return repository.getLinksByChats();
    }

    private boolean linkExists(long chatId, String url) {
        return repository.getLinks(chatId).stream().anyMatch(link -> link.url().equals(url));
    }
}
