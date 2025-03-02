package backend.academy.scrapper.utils;

import backend.academy.scrapper.client.ExternalApiClient;
import backend.academy.scrapper.client.GitHubClient;
import backend.academy.scrapper.entity.Link;
import backend.academy.scrapper.entity.LinkUpdate;
import backend.academy.scrapper.service.LinkService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.web.client.RestTemplateBuilder;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

@Component
@EnableScheduling
public class LinkChecker {
    private final LinkService service;
    private final GitHubClient apiClient;
    private final RestTemplate restTemplate;
    private final String botBaseUrl;

    @Autowired
    public LinkChecker(LinkService service, GitHubClient apiClient, RestTemplateBuilder builder,
                       @Value("${bot.base-url}") String botBaseUrl) {
        this.service = service;
        this.apiClient = apiClient;
        this.restTemplate = builder.build();
        this.botBaseUrl = botBaseUrl;
    }

    @Scheduled(fixedRate = 60000)
    public void checkLinks() {
        for (long chatId : service.getLinksByChat().keySet()) {
            for (Link link : service.getLinks(chatId)) {
                String newLastUpdated = apiClient.getLastUpdated(link.url());
                if (!newLastUpdated.equals(link.lastUpdated()) && !link.lastUpdated().isEmpty()) {
                    LinkUpdate update = new LinkUpdate(link.id(), link.url(), "Обновление найдено",
                        service.getChatIdsByLink(link.url()));
                    restTemplate.postForEntity(botBaseUrl + "/updates", update, Void.class);
                }
                link.lastUpdated(newLastUpdated);
            }
        }
    }
}
