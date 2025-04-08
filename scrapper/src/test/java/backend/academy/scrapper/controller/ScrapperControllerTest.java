package backend.academy.scrapper.controller;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import backend.academy.scrapper.dto.AddLinkRequest;
import backend.academy.scrapper.dto.LinkResponse;
import backend.academy.scrapper.service.LinkService;
import backend.academy.scrapper.sheduler.LinkChecker;
import java.time.LocalDateTime;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

@ExtendWith(MockitoExtension.class)
class ScrapperControllerTest {
    @Mock
    private LinkService linkService;

    @Mock
    private LinkChecker linkChecker;

    @InjectMocks
    private ScrapperController scrapperController;

    @Test
    void testAddLink_ShouldSaveLinkWithTagsAndFilters() {
        long chatId = 123L;
        String url = "https://example.com";
        List<String> tags = List.of("tag1", "tag2");
        List<String> filters = List.of("filter1");

        AddLinkRequest request = new AddLinkRequest(url, tags, filters);

        LocalDateTime lastUpdated = LocalDateTime.of(2024,3,8,12,0,0);
        when(linkChecker.checkAndGetLastUpdated(url)).thenReturn(lastUpdated);

        LinkResponse linkResponse = new LinkResponse(1L, url, tags, filters);
        when(linkService.addLink(eq(chatId), any())).thenReturn(linkResponse);

        ResponseEntity<?> response = scrapperController.addLink(chatId, request);

        assertEquals(HttpStatus.OK, response.getStatusCode());

        LinkResponse savedLinkResponse = (LinkResponse) response.getBody();
        assertNotNull(savedLinkResponse);
        assertEquals(url, savedLinkResponse.url());
        assertEquals(tags, savedLinkResponse.tags());
        assertEquals(filters, savedLinkResponse.filters());

        verify(linkService, times(1)).addLink(eq(chatId), any());
    }

    @Test
    void testRegisterChat_ShouldReturnOk() {
        long chatId = 123L;
        doNothing().when(linkService).addChat(chatId);
        ResponseEntity<?> response = scrapperController.registerChat(chatId);

        assertEquals(HttpStatus.OK, response.getStatusCode());

        verify(linkService, times(1)).addChat(chatId);
    }

    @Test
    void testDeleteChat_ShouldReturnOk() {
        long chatId = 123L;
        doNothing().when(linkService).removeChat(chatId);
        ResponseEntity<?> response = scrapperController.deleteChat(chatId);

        assertEquals(HttpStatus.OK, response.getStatusCode());

        verify(linkService, times(1)).removeChat(chatId);
    }
}
