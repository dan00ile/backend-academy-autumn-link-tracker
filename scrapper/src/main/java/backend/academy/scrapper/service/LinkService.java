package backend.academy.scrapper.service;

import backend.academy.scrapper.model.Link;
import java.util.List;
import java.util.Map;
import java.util.Set;

public interface LinkService {
    void addChat(long chatId);
    void removeChat(long chatId);
    List<Link> getLinks(long chatId);
    boolean addLink(long chatId, Link link);

    Link removeLink(long chatId, String url);

    List<Long> getChatIdsByLink(String url);

    Map<Long, Set<Link>> getLinksByChat();
}
