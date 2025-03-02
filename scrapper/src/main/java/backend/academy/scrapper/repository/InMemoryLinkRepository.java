package backend.academy.scrapper.repository;

import backend.academy.scrapper.entity.Link;
import lombok.Getter;
import org.springframework.stereotype.Repository;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;


@Getter
@Repository
public class InMemoryLinkRepository {
    private final Map<Long, Set<Link>> linksByChat = new HashMap<>();

    public void addChat(long chatId) {
        linksByChat.putIfAbsent(chatId, new HashSet<>());
    }

    public void removeChat(long chatId) {
        linksByChat.remove(chatId);
    }

    public void addLink(long chatId, Link link) {
        if (!linksByChat.containsKey(chatId)) {
            linksByChat.put(chatId, new HashSet<>());
        }

        linksByChat.get(chatId).add(link);
    }

    public void removeLink(long chatId, String url) {
        Set<Link> links = linksByChat.get(chatId);
        if (links != null) {
            links.removeIf(link -> link.url().equals(url));
        }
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
