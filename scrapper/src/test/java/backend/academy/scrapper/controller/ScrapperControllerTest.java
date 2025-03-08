package backend.academy.scrapper.controller;

import backend.academy.scrapper.dto.AddLinkRequest;
import backend.academy.scrapper.model.Link;
import backend.academy.scrapper.repository.InMemoryLinkRepository;
import backend.academy.scrapper.service.LinkService;
import backend.academy.scrapper.service.impl.InMemoryLinkServiceImpl;
import backend.academy.scrapper.utils.LinkChecker;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ScrapperControllerTest {
    @Mock
    private LinkService linkService;

    @Mock
    private LinkChecker linkChecker;

    private ScrapperController scrapperController;

    @BeforeEach
    void setUp() {
        scrapperController = new ScrapperController(linkService, linkChecker);
    }

    @Test
    public void testAddLinkSavesCorrectData() {
        InMemoryLinkRepository mockRepo = mock(InMemoryLinkRepository.class);
        LinkService service = new InMemoryLinkServiceImpl(mockRepo);
        long chatId = 12345L;
        Link link = new Link(1L, "https://example.com", List.of(), List.of(), "2023-01-01");
        when(mockRepo.addLink(chatId, link)).thenReturn(true);
        when(mockRepo.removeLink(chatId, "https://example.com")).thenReturn(link);

        boolean added = service.addLink(chatId, link);
        Link removed = service.removeLink(chatId, "https://example.com");

        assertTrue(added);
        assertEquals(link, removed);
        verify(mockRepo).addLink(chatId, link);
        verify(mockRepo).removeLink(chatId, "https://example.com");
    }

    @Test
    void testAddLink_ShouldSaveLinkWithTagsAndFilters() {
        long chatId = 123L;
        String url = "https://example.com";
        List<String> tags = List.of("tag1", "tag2");
        List<String> filters = List.of("filter1");

        AddLinkRequest request = new AddLinkRequest(url, tags, filters);

        String lastUpdated = "2024-03-08T12:00:00Z";
        when(linkChecker.checkAndGetLastUpdated(url)).thenReturn(lastUpdated);
        when(linkService.addLink(eq(chatId), any(Link.class))).thenReturn(true); // Успешное добавление

        ResponseEntity<?> response = scrapperController.addLink(chatId, request);

        assertEquals(HttpStatus.OK, response.getStatusCode());

        ArgumentCaptor<Link> linkCaptor = ArgumentCaptor.forClass(Link.class);
        verify(linkService, times(1)).addLink(eq(chatId), linkCaptor.capture());

        Link savedLink = linkCaptor.getValue();
        assertEquals(url, savedLink.url());
        assertEquals(tags, savedLink.tags());
        assertEquals(filters, savedLink.filters());
        assertEquals(lastUpdated, savedLink.lastUpdated());
    }

    @Test
    void testAddLink_ShouldReturnConflict_WhenLinkAlreadyExists() {
        long chatId = 123L;
        String url = "https://example.com";
        List<String> tags = List.of("tag1", "tag2");
        List<String> filters = List.of("filter1");

        AddLinkRequest request = new AddLinkRequest(url, tags, filters);

        when(linkChecker.checkAndGetLastUpdated(url)).thenReturn("2024-03-08T12:00:00Z");
        when(linkService.addLink(eq(chatId), any(Link.class))).thenReturn(false);

        ResponseEntity<?> response = scrapperController.addLink(chatId, request);

        assertEquals(HttpStatus.CONFLICT, response.getStatusCode());
    }
}
