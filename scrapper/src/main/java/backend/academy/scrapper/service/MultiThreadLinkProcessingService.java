package backend.academy.scrapper.service;

import backend.academy.scrapper.config.ScrapperConfig;
import backend.academy.scrapper.entity.Link;
import backend.academy.scrapper.sheduler.LinkScheduler;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executor;
import java.util.stream.IntStream;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Service
@Slf4j
@RequiredArgsConstructor
public class MultiThreadLinkProcessingService {
    private final Executor linkProcessingExecutor;
    private final List<LinkScheduler> linkSchedulers;
    private final ScrapperConfig scrapperConfig;
    private final SchedulerPerformanceMonitor performanceMonitor;

    public void processBatchInParallel(List<Link> linksBatch) {
        int threadCount = scrapperConfig.scheduler().threadCount();
        int batchSize = linksBatch.size();

        if (batchSize == 0) {
            log.debug("Пустой батч, пропускаем обработку");
            return;
        }

        var startTime = performanceMonitor.startBatchProcessing(batchSize);

        int chunkSize = Math.max(1, batchSize / threadCount);

        log.info(
                "Начинаем обработку батча из {} ссылок в {} потоках, размер чанка: {}",
                batchSize,
                threadCount,
                chunkSize);

        CompletableFuture<Void>[] futures = IntStream.range(0, threadCount)
                .mapToObj(threadIndex -> {
                    int startIndex = threadIndex * chunkSize;
                    int endIndex =
                            threadIndex == threadCount - 1 ? batchSize : Math.min(startIndex + chunkSize, batchSize);

                    if (startIndex >= batchSize) {
                        return CompletableFuture.completedFuture(null);
                    }

                    List<Link> chunk = linksBatch.subList(startIndex, endIndex);

                    return CompletableFuture.runAsync(() -> processChunk(chunk, threadIndex), linkProcessingExecutor);
                })
                .toArray(CompletableFuture[]::new);

        CompletableFuture.allOf(futures).join();

        performanceMonitor.endBatchProcessing(startTime, batchSize);
    }

    private void processChunk(List<Link> linksChunk, int threadIndex) {
        String threadName = Thread.currentThread().getName();
        log.debug("Поток {} (индекс {}) начинает обработку {} ссылок", threadName, threadIndex, linksChunk.size());

        int processedCount = 0;
        for (Link link : linksChunk) {
            try {
                processLinkWithSchedulers(link);
                processedCount++;
            } catch (Exception e) {
                log.error("Ошибка при обработке ссылки {} в потоке {}", link.url(), threadName, e);
            }
        }

        log.debug(
                "Поток {} (индекс {}) завершил обработку {}/{} ссылок",
                threadName,
                threadIndex,
                processedCount,
                linksChunk.size());
    }

    private void processLinkWithSchedulers(Link link) {
        String url = link.url();

        LinkScheduler appropriateScheduler = linkSchedulers.stream()
                .filter(scheduler -> scheduler.supports(url))
                .findFirst()
                .orElse(null);

        if (appropriateScheduler != null) {
            appropriateScheduler.checkLink(link);
        } else {
            log.warn("Нет подходящего шедулера для ссылки: {}", url);
        }
    }
}
