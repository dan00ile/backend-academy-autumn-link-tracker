package backend.academy.scrapper.utils;

import backend.academy.scrapper.client.ExternalApiClient;
import backend.academy.scrapper.client.ExternalApiClientFactory;
import backend.academy.scrapper.model.Link;
import backend.academy.scrapper.model.LinkUpdate;
import backend.academy.scrapper.service.LinkService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.web.client.RestTemplateBuilder;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

@Component
@EnableScheduling
public class LinkChecker {
    private static final Logger logger = LoggerFactory.getLogger(LinkChecker.class);
    private final LinkService service;
    private final ExternalApiClientFactory clientFactory;
    private final RestTemplate restTemplate;
    private final String botBaseUrl;

    public LinkChecker(
        LinkService service,
        ExternalApiClientFactory clientFactory,
        RestTemplateBuilder builder,
        @Value("${bot.base-url}") String botBaseUrl) {
        this.service = service;
        this.clientFactory = clientFactory;
        this.restTemplate = builder.build();
        this.botBaseUrl = botBaseUrl;
    }

    @Scheduled(fixedRate = 60000)
    public void checkLinks() {
        logger.info("Checking links");
        for (long chatId : service.getLinksByChat().keySet()) {
            for (Link link : service.getLinks(chatId)) {
                String url = link.url();
                try {
                    ExternalApiClient client = clientFactory.getClient(url);
                    String newLastUpdated = client.getLastUpdated(url);
                    if (newLastUpdated != null && !newLastUpdated.equals(link.lastUpdated()) && !link.lastUpdated().isEmpty()) {
                        LinkUpdate update = new LinkUpdate(link.id(), url, "Обновление найдено",
                            service.getChatIdsByLink(url));
                        restTemplate.postForEntity(botBaseUrl + "/updates", update, Void.class);
                    }
                    link.lastUpdated(newLastUpdated);
                } catch (IllegalArgumentException e) {
                    logger.warn("Unsupported URL: {}", url);
                }
            }
        }
    }
}
