package backend.academy.scrapper.service.impl;

import backend.academy.scrapper.entity.Link;
import backend.academy.scrapper.repository.InMemoryLinkRepository;
import backend.academy.scrapper.service.LinkService;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
public class InMemoryLinkServiceImpl implements LinkService {
    InMemoryLinkRepository repository;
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
    public void addLink(long chatId, Link link) {
        repository.addLink(chatId, link);
    }

    @Override
    public void removeLink(long chatId, String url) {
        repository.removeLink(chatId, url);
    }

    @Override
    public List<Long> getChatIdsByLink(String url) {
        return repository.getChatIdsByLink(url);
    }
}
