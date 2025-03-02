package backend.academy.scrapper.service;

import backend.academy.scrapper.entity.Link;
import java.util.List;
import java.util.Map;
import java.util.Set;

public interface LinkService {
    void addChat(long chatId);
    void removeChat(long chatId);
    List<Link> getLinks(long chatId);
    void addLink(long chatId, Link link);

    void removeLink(long chatId, String url);

    List<Long> getChatIdsByLink(String url);

    Map<Long, Set<Link>> getLinksByChat();
}
