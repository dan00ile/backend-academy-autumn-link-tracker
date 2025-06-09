package backend.academy.scrapper.sheduler;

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
import java.util.List;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
@Slf4j
@RequiredArgsConstructor
public class LinkChecker {
    private final LinkService linkService;
    private final List<LinkScheduler> linkSchedulers;
    private final ExternalApiClientFactory clientFactory;
    private final ScrapperConfig scrapperConfig;
    private final MultiThreadLinkProcessingService multiThreadLinkProcessingService;
    private final SchedulerPerformanceMonitor performanceMonitor;

    @Scheduled(fixedDelayString = "${app.bot.update-rate}")
    public void checkLinks() {
        log.atInfo().setMessage("Начинаю многопоточную проверку всех ссылок").log();

        int offset = 0;
        int batchSize = scrapperConfig.database().batchSize();
        int totalProcessed = 0;

        while (true) {
            List<Link> linksBatch = linkService.getAllLinks(offset, batchSize);

            if (linksBatch.isEmpty()) {
                log.atInfo().setMessage("Завершена проверка всех ссылок. Всего обработано: {} ссылок")
                        .addKeyValue("totalProcessed", totalProcessed)
                        .log();
                
                // Логируем общую статистику производительности
                performanceMonitor.logOverallStatistics();
                return;
            }

            log.info("Обрабатываю батч {} ссылок (смещение: {})", linksBatch.size(), offset);
            
            // Используем многопоточную обработку батча
            multiThreadLinkProcessingService.processBatchInParallel(linksBatch);
            
            totalProcessed += linksBatch.size();
            offset += batchSize;
        }
    }

    /**
     * Проверяет одну ссылку с помощью подходящего шедулера
     * @deprecated Используйте MultiThreadLinkProcessingService для многопоточной обработки
     */
    @Deprecated
    private void checkLinkWithSchedulers(Link link) {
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

    public LocalDateTime checkAndGetLastUpdated(String url) {
        try {
            ExternalApiClient client = clientFactory.getClient(url);
            LocalDateTime lastUpdated = client.getLastUpdated(url);

            log.atInfo()
                    .setMessage("Получена первоначальная дата обновления: ")
                    .addKeyValue("url", url)
                    .addKeyValue("lastUpdated", lastUpdated)
                    .log();

            return lastUpdated;
        } catch (InvalidLinkException e) {
            log.atError()
                    .setMessage("Неподдерживаемая ссылка при первичном получении даты обновления: ")
                    .addKeyValue("url", url)
                    .log();
            throw e;
        } catch (NoResponceException e) {
            log.atError().setMessage(e.getMessage()).addKeyValue("url", url).log();
            throw e;
        }
    }
}
