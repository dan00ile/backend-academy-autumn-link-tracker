package backend.academy.scrapper.repository.impl;

import backend.academy.scrapper.model.Link;
import backend.academy.scrapper.repository.LinkRepository;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import org.springframework.stereotype.Repository;

@Repository
public class InMemoryLinkRepository implements LinkRepository {
    private final Map<Long, Set<Link>> linksByChat = new ConcurrentHashMap<>();

    @Override
    public void addChat(long chatId) {
        linksByChat.putIfAbsent(chatId, new HashSet<>());
    }

    @Override
    public void removeChat(long chatId) {
        linksByChat.remove(chatId);
    }

    @Override
    public boolean addLink(long chatId, Link link) {
        if (!linksByChat.containsKey(chatId)) {
            linksByChat.put(chatId, new HashSet<>());
        }

        if (linksByChat.get(chatId).contains(link)) {
            return false;
        }

        linksByChat.get(chatId).add(link);
        return true;
    }

    @Override
    public Link removeLink(long chatId, String url) {
        Set<Link> links = linksByChat.get(chatId);

        for (Link link : links) {
            if (link.url().equals(url)) {
                links.remove(link);
                return link;
            }
        }
        return null;
    }

    @Override
    public List<Link> getLinks(long chatId) {
        return new ArrayList<>(linksByChat.getOrDefault(chatId, new HashSet<>()));
    }

    @Override
    public List<Long> getChatIdsByLink(String url) {
        return linksByChat.entrySet().stream()
                .filter(entry ->
                        entry.getValue().stream().anyMatch(link -> link.url().equals(url)))
                .map(Map.Entry::getKey)
                .toList();
    }

    @Override
    public Map<Long, Set<Link>> getLinksByChats() {
        return linksByChat;
    }
}
