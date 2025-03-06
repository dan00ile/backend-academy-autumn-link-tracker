package backend.academy.scrapper.repository;

import backend.academy.scrapper.model.Link;
import lombok.Getter;
import org.springframework.stereotype.Repository;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;


@Getter
@Repository
public class InMemoryLinkRepository {
    private final Map<Long, Set<Link>> linksByChat = new ConcurrentHashMap<>();

    public void addChat(long chatId) {
        linksByChat.putIfAbsent(chatId, new HashSet<>());
    }

    public void removeChat(long chatId) {
        linksByChat.remove(chatId);
    }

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

    public Link removeLink(long chatId, String url) {
        Set<Link> links = linksByChat.get(chatId);

        if (links == null) {
            return null;
        }

        for (Link link : links) {
            if (link.url().equals(url)) {
                links.remove(link);
                return link;
            }
        }
        return null;
    }

    public List<Link> getLinks(long chatId) {
        return new ArrayList<>(linksByChat.getOrDefault(chatId, new HashSet<>()));
    }

    public List<Long> getChatIdsByLink(String url) {
        return linksByChat.entrySet().stream()
            .filter(entry -> entry.getValue().stream().anyMatch(link -> link.url().equals(url)))
            .map(Map.Entry::getKey).collect(Collectors.toList());
    }
}
