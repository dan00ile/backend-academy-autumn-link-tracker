package backend.academy.scrapper.sheduler;

import backend.academy.scrapper.client.ExternalApiClient;
import backend.academy.scrapper.client.ExternalApiClientFactory;
import backend.academy.scrapper.config.ScrapperConfig;
import backend.academy.scrapper.dto.LinkUpdate;
import backend.academy.scrapper.exception.InvalidLinkException;
import backend.academy.scrapper.exception.NoResponceException;
import backend.academy.scrapper.model.Link;
import backend.academy.scrapper.service.impl.InMemoryLinkService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.web.client.RestTemplateBuilder;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

@Component
@Slf4j
public class LinkChecker {
    private final InMemoryLinkService service;
    private final ExternalApiClientFactory clientFactory;
    private final RestTemplate restTemplate;
    private final ScrapperConfig scrapperConfig;

    public LinkChecker(
            InMemoryLinkService service,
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

        for (long chatId : service.getLinksByChats().keySet()) {
            for (Link link : service.getLinks(chatId)) {
                String url = link.url();
                try {
                    ExternalApiClient client = clientFactory.getClient(url);
                    String newLastUpdated = client.getLastUpdated(url);

                    if (newLastUpdated != null
                            && !newLastUpdated.equals(link.lastUpdated())
                            && !link.lastUpdated().isEmpty()) {
                        log.info("Найдено обновление для ссылки: {}", url);

                        LinkUpdate update =
                                new LinkUpdate(link.id(), url, "Обновление найдено", service.getChatIdsByLink(url));
                        restTemplate.postForEntity(scrapperConfig.bot().baseUrl() + "/updates", update, Void.class);
                    }

                    link.lastUpdated(newLastUpdated);
                } catch (InvalidLinkException e) {
                    log.atError()
                            .setMessage("Неподдерживаемая ссылка при проверке всех ссылок: ")
                            .addKeyValue("url", url)
                            .addKeyValue("chatID", chatId)
                            .log();
                } catch (NoResponceException e) {
                    log.atError()
                            .setMessage(e.getMessage())
                            .addKeyValue("url", url)
                            .addKeyValue("chatID", chatId)
                            .log();
                }
            }
        }
    }

    public String checkAndGetLastUpdated(String url) {
        try {
            ExternalApiClient client = clientFactory.getClient(url);
            String lastUpdated = client.getLastUpdated(url);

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
