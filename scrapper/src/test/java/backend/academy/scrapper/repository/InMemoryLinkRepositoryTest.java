package backend.academy.scrapper.repository;

import static org.junit.jupiter.api.Assertions.*;
/*
import backend.academy.scrapper.model.Link;
import backend.academy.scrapper.repository.impl.InMemoryLinkRepository;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;

@Disabled
class InMemoryLinkRepositoryTest {
    private InMemoryLinkRepository linkRepository;

    @BeforeEach
    void setUp() {
        linkRepository = new InMemoryLinkRepository();
    }

    @Test
    void testAddChat_ShouldAddNewChat() {
        long chatId = 123L;

        linkRepository.addChat(chatId);

        assertTrue(linkRepository.getLinksByChats().containsKey(chatId));
    }

    @Test
    void testRemoveChat_ShouldRemoveChat() {
        long chatId = 123L;

        linkRepository.addChat(chatId);
        linkRepository.removeChat(chatId);

        assertFalse(linkRepository.getLinksByChats().containsKey(chatId));
    }

    @Test
    void testAddLink_ShouldAddLink() {
        long chatId = 123L;
        String url = "https://example.com";
        Link link = new Link(1L, url, List.of(), List.of(), "2023-01-01");

        linkRepository.addChat(chatId);
        boolean added = linkRepository.addLink(chatId, link);

        assertTrue(added);
        assertTrue(linkRepository.getLinks(chatId).contains(link));
    }

    @Test
    void testAddLink_ShouldNotAddDuplicateLink() {
        long chatId = 123L;
        String url = "https://example.com";
        Link link = new Link(1L, url, List.of(), List.of(), "2023-01-01");

        linkRepository.addChat(chatId);
        linkRepository.addLink(chatId, link);
        boolean addedAgain = linkRepository.addLink(chatId, link);

        assertFalse(addedAgain);
    }

    @Test
    void testRemoveLink_ShouldRemoveLink() {
        long chatId = 123L;
        String url = "https://example.com";
        Link link = new Link(1L, url, List.of(), List.of(), "2023-01-01");

        linkRepository.addChat(chatId);
        linkRepository.addLink(chatId, link);
        Link removedLink = linkRepository.removeLink(chatId, url);

        assertNotNull(removedLink);
        assertEquals(url, removedLink.url());
        assertFalse(linkRepository.getLinks(chatId).contains(link));
    }

    @Test
    void testRemoveLink_ShouldReturnNullWhenLinkNotFound() {
        long chatId = 123L;
        String url = "https://example.com";

        linkRepository.addChat(chatId);
        Link removedLink = linkRepository.removeLink(chatId, url);

        assertNull(removedLink); // No link to remove
    }

    @Test
    void testGetLinks_ShouldReturnLinksForChat() {
        long chatId = 123L;
        String url1 = "https://example.com";
        String url2 = "https://example2.com";
        Link link1 = new Link(1L, url1, List.of(), List.of(), "2023-01-01");
        Link link2 = new Link(2L, url2, List.of(), List.of(), "2023-01-02");

        linkRepository.addChat(chatId);
        linkRepository.addLink(chatId, link1);
        linkRepository.addLink(chatId, link2);

        List<Link> links = linkRepository.getLinks(chatId);

        assertEquals(2, links.size());
        assertTrue(links.contains(link1));
        assertTrue(links.contains(link2));
    }

    @Test
    void testGetChatIdsByLink_ShouldReturnChatIdsWithLink() {
        long chatId1 = 123L;
        long chatId2 = 456L;
        String url = "https://example.com";
        Link link = new Link(1L, url, List.of(), List.of(), "2023-01-01");

        linkRepository.addChat(chatId1);
        linkRepository.addChat(chatId2);
        linkRepository.addLink(chatId1, link);
        linkRepository.addLink(chatId2, link);

        List<Long> chatIds = linkRepository.getChatIdsByLink(url);

        assertEquals(2, chatIds.size());
        assertTrue(chatIds.contains(chatId1));
        assertTrue(chatIds.contains(chatId2));
    }

    @Test
    void testGetChatIdsByLink_ShouldReturnEmptyListWhenNoLink() {
        long chatId = 123L;
        String url = "https://example.com";

        linkRepository.addChat(chatId);

        List<Long> chatIds = linkRepository.getChatIdsByLink(url);

        assertTrue(chatIds.isEmpty());
    }
}


 */
