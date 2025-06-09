package backend.academy.scrapper.sheduler;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

import backend.academy.scrapper.client.ExternalApiClient;
import backend.academy.scrapper.client.ExternalApiClientFactory;
import backend.academy.scrapper.config.ScrapperConfig;
import backend.academy.scrapper.entity.Link;
import backend.academy.scrapper.exception.InvalidLinkException;
import backend.academy.scrapper.exception.NoResponceException;
import backend.academy.scrapper.service.LinkService;
import backend.academy.scrapper.service.MultiThreadLinkProcessingService;
import backend.academy.scrapper.service.SchedulerPerformanceMonitor;
import java.time.LocalDateTime;
import java.util.Collections;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class LinkCheckerTest {

    @Mock
    private LinkService linkService;

    @Mock
    private LinkScheduler linkScheduler;

    @Mock
    private ExternalApiClientFactory clientFactory;

    @Mock
    private ExternalApiClient externalApiClient;

    @Mock
    private ScrapperConfig scrapperConfig;

    @Mock
    private ScrapperConfig.DataBaseCredentials databaseConfig;

    @Mock 
    private MultiThreadLinkProcessingService multiThreadLinkProcessingService;

    @Mock
    private SchedulerPerformanceMonitor performanceMonitor;

    private LinkChecker linkChecker;

    @BeforeEach
    void setUp() {
        // Базовая настройка без stubbing - добавим их в конкретных тестах
        linkChecker = new LinkChecker(linkService, List.of(linkScheduler), clientFactory, scrapperConfig, 
                                      multiThreadLinkProcessingService, performanceMonitor);
    }

    @Test
    void checkLinks_ShouldProcessAllLinksInBatches() {
        when(scrapperConfig.database()).thenReturn(databaseConfig);
        when(databaseConfig.batchSize()).thenReturn(10);

        Link link1 = createTestLink(1L, "https://github.com/test1");
        Link link2 = createTestLink(2L, "https://github.com/test2");
        Link link3 = createTestLink(3L, "https://github.com/test3");

        when(linkService.getAllLinks(0, 10)).thenReturn(List.of(link1, link2));
        when(linkService.getAllLinks(10, 10)).thenReturn(List.of(link3));
        when(linkService.getAllLinks(20, 10)).thenReturn(Collections.emptyList());

        when(linkScheduler.supports(anyString())).thenReturn(true);

        linkChecker.checkLinks();

        verify(linkService).getAllLinks(0, 10);
        verify(linkService).getAllLinks(10, 10);
        verify(linkService).getAllLinks(20, 10);

        verify(linkScheduler).checkLink(link1);
        verify(linkScheduler).checkLink(link2);
        verify(linkScheduler).checkLink(link3);
    }

    @Test
    void checkLinks_ShouldStopWhenNoMoreLinks() {
        when(scrapperConfig.database()).thenReturn(databaseConfig);
        when(databaseConfig.batchSize()).thenReturn(10);

        when(linkService.getAllLinks(0, 10)).thenReturn(Collections.emptyList());

        linkChecker.checkLinks();

        verify(linkService, times(1)).getAllLinks(0, 10);
        verify(linkService, never()).getAllLinks(10, 10);
        verify(linkScheduler, never()).checkLink(any());
    }

    @Test
    void checkLinks_ShouldLogWarningWhenNoAppropriateScheduler() {
        when(scrapperConfig.database()).thenReturn(databaseConfig);
        when(databaseConfig.batchSize()).thenReturn(10);

        Link link = createTestLink(1L, "https://unsupported.com/test");

        when(linkService.getAllLinks(0, 10)).thenReturn(List.of(link));
        when(linkService.getAllLinks(10, 10)).thenReturn(Collections.emptyList());

        when(linkScheduler.supports(link.url())).thenReturn(false);

        linkChecker.checkLinks();

        verify(linkScheduler, never()).checkLink(any());
    }

    @Test
    void checkLinks_ShouldUseCorrectSchedulerForLink() {
        when(scrapperConfig.database()).thenReturn(databaseConfig);
        when(databaseConfig.batchSize()).thenReturn(10);

        Link githubLink = createTestLink(1L, "https://github.com/test");
        Link stackOverflowLink = createTestLink(2L, "https://stackoverflow.com/questions/123");

        LinkScheduler githubScheduler = mock(LinkScheduler.class);
        LinkScheduler stackOverflowScheduler = mock(LinkScheduler.class);

        when(githubScheduler.supports("https://github.com/test")).thenReturn(true);
        when(stackOverflowScheduler.supports("https://stackoverflow.com/questions/123"))
                .thenReturn(true);

        linkChecker = new LinkChecker(
                linkService, List.of(githubScheduler, stackOverflowScheduler), clientFactory, scrapperConfig,
                multiThreadLinkProcessingService, performanceMonitor);

        when(linkService.getAllLinks(0, 10)).thenReturn(List.of(githubLink, stackOverflowLink));
        when(linkService.getAllLinks(10, 10)).thenReturn(Collections.emptyList());

        linkChecker.checkLinks();

        verify(githubScheduler).checkLink(githubLink);
        verify(githubScheduler, never()).checkLink(stackOverflowLink);
        verify(stackOverflowScheduler).checkLink(stackOverflowLink);
        verify(stackOverflowScheduler, never()).checkLink(githubLink);
    }

    @Test
    void checkAndGetLastUpdated_ShouldReturnLastUpdatedTime() {
        String url = "https://github.com/test/repo";
        LocalDateTime expectedTime = LocalDateTime.now();

        when(clientFactory.getClient(url)).thenReturn(externalApiClient);
        when(externalApiClient.getLastUpdated(url)).thenReturn(expectedTime);

        LocalDateTime result = linkChecker.checkAndGetLastUpdated(url);

        assertThat(result).isEqualTo(expectedTime);
        verify(clientFactory).getClient(url);
        verify(externalApiClient).getLastUpdated(url);
    }

    @Test
    void checkAndGetLastUpdated_ShouldThrowInvalidLinkException() {
        String url = "https://unsupported.com/test";

        when(clientFactory.getClient(url)).thenThrow(new InvalidLinkException("Неподдерживаемая ссылка"));

        assertThatThrownBy(() -> linkChecker.checkAndGetLastUpdated(url))
                .isInstanceOf(InvalidLinkException.class)
                .hasMessageContaining("Неподдерживаемая ссылка");

        verify(clientFactory).getClient(url);
        verify(externalApiClient, never()).getLastUpdated(anyString());
    }

    @Test
    void checkAndGetLastUpdated_ShouldThrowNoResponceException() {
        String url = "https://github.com/test/repo";

        when(clientFactory.getClient(url)).thenReturn(externalApiClient);
        when(externalApiClient.getLastUpdated(url)).thenThrow(new NoResponceException("Нет ответа от сервера"));

        assertThatThrownBy(() -> linkChecker.checkAndGetLastUpdated(url))
                .isInstanceOf(NoResponceException.class)
                .hasMessageContaining("Нет ответа от сервера");

        verify(clientFactory).getClient(url);
        verify(externalApiClient).getLastUpdated(url);
    }

    @Test
    void checkLinks_ShouldRespectBatchSize() {
        when(scrapperConfig.database()).thenReturn(databaseConfig);
        when(databaseConfig.batchSize()).thenReturn(5);
        linkChecker = new LinkChecker(linkService, List.of(linkScheduler), clientFactory, scrapperConfig,
                                      multiThreadLinkProcessingService, performanceMonitor);

        Link link1 = createTestLink(1L, "https://github.com/test1");
        when(linkService.getAllLinks(0, 5)).thenReturn(List.of(link1));
        when(linkService.getAllLinks(5, 5)).thenReturn(Collections.emptyList());

        when(linkScheduler.supports(anyString())).thenReturn(true);

        linkChecker.checkLinks();

        ArgumentCaptor<Integer> batchSizeCaptor = ArgumentCaptor.forClass(Integer.class);
        verify(linkService, atLeastOnce()).getAllLinks(anyInt(), batchSizeCaptor.capture());

        List<Integer> capturedBatchSizes = batchSizeCaptor.getAllValues();
        assertThat(capturedBatchSizes).allMatch(size -> size == 5);
    }

    private Link createTestLink(Long id, String url) {
        Link link = new Link();
        link.id(id);
        link.url(url);
        link.lastUpdated(LocalDateTime.now());
        return link;
    }
}
