package backend.academy.scrapper.utils;

import backend.academy.scrapper.entity.Link;
import backend.academy.scrapper.service.LinkService;
import lombok.RequiredArgsConstructor;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

@Component
@EnableScheduling
@RequiredArgsConstructor
public class LinkChecker {
    private final LinkService service;
    private final ExternalApiClient apiClient;
    private final RestTemplate restTemplate;
    private final String botBaseUrl;

    @Scheduled(fixedRate = 60000)
    public void checkLinks() {
        for (long chatId : service.getLinksByChat().keySet()) {
            for (Link link : service.getLinks(chatId)) {
                String newLastUpdated = apiClient.getLastUpdated(link.getUrl());
                if (!newLastUpdated.equals(link.getLastUpdated()) && !link.getLastUpdated().isEmpty()) {
                    LinkUpdate update = new LinkUpdate(link.getId(), link.getUrl(), "Обновление найдено",
                        service.getChatIdsByLink(link.getUrl()));
                    restTemplate.postForEntity(botBaseUrl + "/updates", update, Void.class);
                }
                link.setLastUpdated(newLastUpdated);
            }
        }
    }
}
