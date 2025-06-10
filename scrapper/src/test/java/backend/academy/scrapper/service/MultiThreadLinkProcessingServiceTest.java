package backend.academy.scrapper.service;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import backend.academy.scrapper.config.ScrapperConfig;
import backend.academy.scrapper.entity.Link;
import backend.academy.scrapper.sheduler.LinkScheduler;
import java.time.LocalDateTime;
import java.util.List;
import java.util.concurrent.Executor;
import java.util.concurrent.Executors;
import java.util.stream.IntStream;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class MultiThreadLinkProcessingServiceTest {

    @Mock
    private LinkScheduler linkScheduler;

    @Mock
    private ScrapperConfig scrapperConfig;

    @Mock
    private ScrapperConfig.SchedulerCredentials schedulerCredentials;

    @Mock
    private SchedulerPerformanceMonitor performanceMonitor;

    private MultiThreadLinkProcessingService service;

    @BeforeEach
    void setUp() {
        Executor executor = Executors.newFixedThreadPool(4);

        when(scrapperConfig.scheduler()).thenReturn(schedulerCredentials);
        when(schedulerCredentials.threadCount()).thenReturn(4);
        lenient().when(schedulerCredentials.queueCapacity()).thenReturn(200);

        service = new MultiThreadLinkProcessingService(
                executor, List.of(linkScheduler), scrapperConfig, performanceMonitor);
    }

    private void setupMocksForProcessing() {
        when(linkScheduler.supports(anyString())).thenReturn(true);
        doNothing().when(linkScheduler).checkLink(any(Link.class));

        when(performanceMonitor.startBatchProcessing(any(Integer.class))).thenReturn(LocalDateTime.now());
        doNothing().when(performanceMonitor).endBatchProcessing(any(LocalDateTime.class), any(Integer.class));
    }

    @Test
    void shouldProcessEmptyBatch() {
        List<Link> emptyBatch = List.of();

        service.processBatchInParallel(emptyBatch);

        verify(performanceMonitor, times(0)).startBatchProcessing(any(Integer.class));
        verify(linkScheduler, times(0)).checkLink(any(Link.class));
    }

    @Test
    void shouldProcessBatchWithFourLinks() {
        setupMocksForProcessing();
        List<Link> batch = createTestLinks(4);

        service.processBatchInParallel(batch);

        verify(performanceMonitor, times(1)).startBatchProcessing(4);
        verify(performanceMonitor, times(1)).endBatchProcessing(any(LocalDateTime.class), any(Integer.class));
        verify(linkScheduler, times(4)).checkLink(any(Link.class));
    }

    @Test
    void shouldProcessLargeBatchWith1000Links() {
        setupMocksForProcessing();
        List<Link> largeBatch = createTestLinks(1000);

        service.processBatchInParallel(largeBatch);

        verify(performanceMonitor, times(1)).startBatchProcessing(1000);
        verify(performanceMonitor, times(1)).endBatchProcessing(any(LocalDateTime.class), any(Integer.class));
        verify(linkScheduler, times(1000)).checkLink(any(Link.class));
    }

    @Test
    void shouldProcessBatchWithLessLinksThanThreads() {
        setupMocksForProcessing();
        List<Link> smallBatch = createTestLinks(2);

        service.processBatchInParallel(smallBatch);

        verify(performanceMonitor, times(1)).startBatchProcessing(2);
        verify(performanceMonitor, times(1)).endBatchProcessing(any(LocalDateTime.class), any(Integer.class));
        verify(linkScheduler, times(2)).checkLink(any(Link.class));
    }

    private List<Link> createTestLinks(int count) {
        return IntStream.range(0, count)
                .mapToObj(i -> new Link(
                        (long) i,
                        "https://github.com/user/repo" + i,
                        LocalDateTime.now().minusHours(i)))
                .toList();
    }
}
