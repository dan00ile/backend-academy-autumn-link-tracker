package backend.academy.scrapper.sheduler;

import backend.academy.scrapper.client.ExternalApiClient;
import backend.academy.scrapper.config.ScrapperConfig;
import backend.academy.scrapper.dto.Change;
import backend.academy.scrapper.dto.LinkUpdate;
import backend.academy.scrapper.entity.Link;
import backend.academy.scrapper.exception.InvalidLinkException;
import backend.academy.scrapper.exception.NoResponceException;
import backend.academy.scrapper.service.ChatLinkService;
import backend.academy.scrapper.service.LinkService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.client.RestTemplate;
import java.time.LocalDateTime;
import java.util.List;

@Slf4j
@RequiredArgsConstructor
public abstract class AbstractLinkScheduler implements LinkScheduler {
    protected final LinkService linkService;
    protected final ChatLinkService chatLinkService;
    protected final RestTemplate restTemplate;
    protected final ScrapperConfig scrapperConfig;

    @Override
    public void checkLink(Link link) {
        String url = link.url();
        if (!supports(url)) {
            return;
        }

        try {
            ExternalApiClient client = getClient();
            LocalDateTime newLastUpdated = client.getLastUpdated(url);

            if (newLastUpdated != null && newLastUpdated.isAfter(link.lastUpdated())) {
                log.info("Найдено обновление для ссылки: {}", url);

                List<? extends Change> changes = getChanges(url, link.lastUpdated());
                List<Long> chatIds = chatLinkService.getChatIdsByLink(url);

                for (Change change : changes) {
                    String description = change.getDescription();

                    log.info("Обновление: {}", description);
                    LinkUpdate update = new LinkUpdate(link.id(), url, description, chatIds);
                    restTemplate.postForEntity(
                        scrapperConfig.bot().baseUrl() + "/updates",
                        update,
                        Void.class
                    );
                }
                linkService.updateLastUpdatedForLink(url, newLastUpdated);
            }
        } catch (InvalidLinkException e) {
            log.atError()
                .setMessage("Неподдерживаемая ссылка при проверке: ")
                .addKeyValue("url", url)
                .addKeyValue("error", e.getMessage())
                .log();
        } catch (NoResponceException e) {
            log.atError()
                .setMessage("Нет ответа от сервера при проверке: ")
                .addKeyValue("url", url)
                .addKeyValue("error", e.getMessage())
                .log();
        } catch (Exception e) {
            log.atError()
                .setMessage("Неожиданная ошибка при проверке ссылки: ")
                .addKeyValue("url", url)
                .addKeyValue("error", e.getMessage())
                .setCause(e)
                .log();
        }
    }

    protected abstract ExternalApiClient getClient();
} 