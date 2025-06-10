package backend.academy.scrapper.service;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicLong;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

@Component
@Slf4j
public class SchedulerPerformanceMonitor {

    private final AtomicInteger totalBatchesProcessed = new AtomicInteger(0);
    private final AtomicLong totalLinksProcessed = new AtomicLong(0);
    private final AtomicLong totalProcessingTime = new AtomicLong(0);
    private final AtomicInteger currentActiveBatches = new AtomicInteger(0);

    public LocalDateTime startBatchProcessing(int batchSize) {
        int activeBatches = currentActiveBatches.incrementAndGet();
        log.debug("Начата обработка батча размером {}. Активных батчей: {}", batchSize, activeBatches);
        return LocalDateTime.now();
    }

    public void endBatchProcessing(LocalDateTime startTime, int batchSize) {
        LocalDateTime endTime = LocalDateTime.now();
        Duration processingDuration = Duration.between(startTime, endTime);
        long processingTimeMs = processingDuration.toMillis();

        int activeBatches = currentActiveBatches.decrementAndGet();
        int totalBatches = totalBatchesProcessed.incrementAndGet();
        long totalLinks = totalLinksProcessed.addAndGet(batchSize);
        long totalTime = totalProcessingTime.addAndGet(processingTimeMs);

        double avgTimePerBatch = totalBatches > 0 ? (double) totalTime / totalBatches : 0;
        double avgLinksPerSecond = processingTimeMs > 0 ? (double) batchSize / processingTimeMs * 1000 : 0;

        log.info(
                "Завершена обработка батча: размер={}, время={}мс, скорость={} ссылок/сек, активных батчей={}",
                batchSize,
                processingTimeMs,
                String.format("%.2f", avgLinksPerSecond),
                activeBatches);

        if (totalBatches % 10 == 0) {
            logOverallStatistics(totalBatches, totalLinks, avgTimePerBatch);
        }
    }

    public void logOverallStatistics() {
        int totalBatches = totalBatchesProcessed.get();
        long totalLinks = totalLinksProcessed.get();
        long totalTime = totalProcessingTime.get();

        double avgTimePerBatch = totalBatches > 0 ? (double) totalTime / totalBatches : 0;

        logOverallStatistics(totalBatches, totalLinks, avgTimePerBatch);
    }

    private void logOverallStatistics(int totalBatches, long totalLinks, double avgTimePerBatch) {
        log.info("=== Статистика производительности шедулера ===");
        log.info("Всего обработано батчей: {}", totalBatches);
        log.info("Всего обработано ссылок: {}", totalLinks);
        log.info("Среднее время обработки батча: {}мс", String.format("%.2f", avgTimePerBatch));
        log.info("Активных батчей сейчас: {}", currentActiveBatches.get());

        if (totalBatches > 0) {
            double avgLinksPerBatch = (double) totalLinks / totalBatches;
            log.info("Среднее количество ссылок в батче: {}", String.format("%.1f", avgLinksPerBatch));
        }
        log.info("--- Конец статистики производительности ---");
    }

    public void resetStatistics() {
        totalBatchesProcessed.set(0);
        totalLinksProcessed.set(0);
        totalProcessingTime.set(0);
        currentActiveBatches.set(0);
        log.info("Статистика производительности сброшена");
    }

    public long getTotalLinksProcessed() {
        return totalLinksProcessed.get();
    }

    public int getTotalBatchesProcessed() {
        return totalBatchesProcessed.get();
    }
}
