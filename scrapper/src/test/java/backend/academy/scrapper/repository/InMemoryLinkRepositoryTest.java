package backend.academy.scrapper.repository;

import backend.academy.scrapper.model.Link;
import backend.academy.scrapper.service.LinkService;
import backend.academy.scrapper.service.impl.InMemoryLinkServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class InMemoryLinkRepositoryTest {
    @Mock
    private InMemoryLinkRepository mockRepo;

    private LinkService service;

    @BeforeEach
    public void setUp() {
        service = new InMemoryLinkServiceImpl(mockRepo);
    }

    @Test
    public void testAddLinkSavesCorrectData() {
        long chatId = 12345L;
        Link link = new Link(1L, "https://example.com", List.of("tag1", "tag2"), List.of("filter1"), "2023-01-01");
        when(mockRepo.addLink(chatId, link)).thenReturn(true);

        boolean result = service.addLink(chatId, link);

        assertTrue(result);
        verify(mockRepo).addLink(chatId, link);
    }

    @Test
    void testAddLink_ShouldReturnFalseIfLinkAlreadyExists() {
        InMemoryLinkRepository repository = new InMemoryLinkRepository();
        long chatId = 1L;
        Link link = new Link(1, "https://example.com", List.of("tag1", "tag2"), List.of("filter1"), "2023-01-01");

        repository.addChat(chatId);

        boolean firstAdd = repository.addLink(chatId, link);
        boolean secondAdd = repository.addLink(chatId, link);

        assertTrue(firstAdd, "Первая вставка должна вернуть true");
        assertFalse(secondAdd, "Повторная вставка должна вернуть false");
    }


}
