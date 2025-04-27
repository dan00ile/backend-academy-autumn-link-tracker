package backend.academy.scrapper.sheduler;

import backend.academy.scrapper.client.ExternalApiClient;
import backend.academy.scrapper.client.ExternalApiClientFactory;
import backend.academy.scrapper.config.ScrapperConfig;
import backend.academy.scrapper.dto.GitHubChange;
import backend.academy.scrapper.dto.LinkUpdate;
import backend.academy.scrapper.dto.StackOverflowChange;
import backend.academy.scrapper.entity.Link;
import backend.academy.scrapper.exception.InvalidLinkException;
import backend.academy.scrapper.exception.NoResponceException;
import backend.academy.scrapper.service.LinkService;
import backend.academy.scrapper.service.impl.MySQLLinkService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.web.client.RestTemplateBuilder;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;
import java.time.LocalDateTime;
import java.util.List;

@Component
@Slf4j
public class LinkChecker {
    private final LinkService service;
    private final ExternalApiClientFactory clientFactory;
    private final RestTemplate restTemplate;
    private final ScrapperConfig scrapperConfig;

    public LinkChecker(
        LinkService service,
        ExternalApiClientFactory clientFactory,
        RestTemplateBuilder builder,
        ScrapperConfig scrapperConfig) {
        this.service = service;
        this.clientFactory = clientFactory;
        this.restTemplate = builder.build();
        this.scrapperConfig = scrapperConfig;
    }

    @Scheduled(fixedDelayString = "${app.bot.update-rate}")
    public void checkLinks() {
        log.atInfo().setMessage("Проверка всех ссылок").log();

        int offset = 0;
        int batchSize = scrapperConfig.database().batchSize();

        while (true) {
            List<Link> allLinks = service.getAllLinks(offset, batchSize);

            if (allLinks.isEmpty()) {
                log.atInfo().setMessage("Заканчиваю проверять ссылки").log();
                return;
            }

            for (Link link : allLinks) {
                String url = link.url();
                try {
                    ExternalApiClient client = clientFactory.getClient(url);
                    LocalDateTime newLastUpdated = client.getLastUpdated(url);

                    if (newLastUpdated != null && newLastUpdated.isAfter(link.lastUpdated())) {
                        log.info("Найдено обновление для ссылки: {}", url);

                        List<?> changes = client.getNewChanges(url, link.lastUpdated());

                        List<Long> chatIds = service.getChatIdsByLink(url);

                        for (Object change : changes) {
                            String description = buildChangeDescription(change);

                            log.info("Обновление: {}", description);
                            LinkUpdate update = new LinkUpdate(link.id(), url, description, chatIds);
                            restTemplate.postForEntity(
                                scrapperConfig.bot().baseUrl() + "/updates",
                                update,
                                Void.class
                            );
                        }
                        service.updateLastUpdatedForLink(url, newLastUpdated);
                    }
                } catch (InvalidLinkException e) {
                    log.atError()
                        .setMessage("Неподдерживаемая ссылка при проверке всех ссылок: ")
                        .addKeyValue("url", url)
                        .log();
                } catch (NoResponceException e) {
                    log.atError()
                        .setMessage(e.getMessage())
                        .addKeyValue("url", url)
                        .log();
                }
            }
            offset += batchSize;
        }

    }

    private String buildChangeDescription(Object change) {
        if (change instanceof StackOverflowChange(
            String type, String questionTitle, String username, LocalDateTime creationTime, String preview
        )) {
            return String.format(
                "Новый %s для вопроса \"%s\":\n" +
                    "Пользователь: %s\n" +
                    "Время создания: %s\n" +
                    "Превью: %s",
                type,
                questionTitle,
                username,
                creationTime.toString(),
                preview
            );
        } else if (change instanceof GitHubChange(
            String type, String title, String username, LocalDateTime creationTime, String preview
        )) {
            return String.format(
                "Новый %s: \"%s\"\n" +
                    "Пользователь: %s\n" +
                    "Время создания: %s\n" +
                    "Превью: %s",
                type,
                title,
                username,
                creationTime.toString(),
                preview
            );
        } else {
            return "Неизвестное обновление";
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
