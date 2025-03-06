package backend.academy.scrapper.service.impl;

import backend.academy.scrapper.model.Link;
import backend.academy.scrapper.repository.InMemoryLinkRepository;
import backend.academy.scrapper.service.LinkService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import java.util.List;
import java.util.Map;
import java.util.Set;

@Service
@RequiredArgsConstructor
public class InMemoryLinkServiceImpl implements LinkService {
    private final InMemoryLinkRepository repository;

    @Override
    public void addChat(long chatId) {
        repository.addChat(chatId);
    }

    @Override
    public void removeChat(long chatId) {
        repository.removeChat(chatId);
    }

    @Override
    public List<Link> getLinks(long chatId) {
        return repository.getLinks(chatId);
    }

    @Override
    public boolean addLink(long chatId, Link link) {
        return repository.addLink(chatId, link);
    }

    @Override
    public Link removeLink(long chatId, String url) {
        return repository.removeLink(chatId, url);
    }

    @Override
    public List<Long> getChatIdsByLink(String url) {
        return repository.getChatIdsByLink(url);
    }

    @Override
    public Map<Long, Set<Link>> getLinksByChat() {
        return repository.linksByChat();
    }
}
