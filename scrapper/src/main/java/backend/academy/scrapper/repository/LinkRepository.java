package backend.academy.scrapper.repository;

import backend.academy.scrapper.model.Link;
import java.util.List;
import java.util.Map;
import java.util.Set;

public interface LinkRepository {
    void addChat(long chatId);

    void removeChat(long chatId);

    boolean addLink(long chatId, Link link);

    Link removeLink(long chatId, String url);

    List<Link> getLinks(long chatId);

    List<Long> getChatIdsByLink(String url);

    Map<Long, Set<Link>> getLinksByChats();
}
