package backend.academy.scrapper.sheduler;

import backend.academy.scrapper.client.ExternalApiClient;
import backend.academy.scrapper.client.StackOverflowClient;
import backend.academy.scrapper.config.ScrapperConfig;
import backend.academy.scrapper.config.SystemConstants;
import backend.academy.scrapper.dto.Change;
import backend.academy.scrapper.service.ChatLinkService;
import backend.academy.scrapper.service.LinkService;
import java.time.LocalDateTime;
import java.util.List;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

@Component
public class StackOverflowLinkScheduler extends AbstractLinkScheduler {
    private final StackOverflowClient stackOverflowClient;

    public StackOverflowLinkScheduler(
            LinkService linkService,
            ChatLinkService chatLinkService,
            RestTemplate restTemplate,
            ScrapperConfig scrapperConfig,
            StackOverflowClient stackOverflowClient) {
        super(linkService, chatLinkService, restTemplate, scrapperConfig);
        this.stackOverflowClient = stackOverflowClient;
    }

    @Override
    protected ExternalApiClient getClient() {
        return stackOverflowClient;
    }

    @Override
    public List<? extends Change> getChanges(String url, LocalDateTime since) {
        return stackOverflowClient.getNewChanges(url, since);
    }

    @Override
    public boolean supports(String url) {
        return url.contains(SystemConstants.STACK_OVERFLOW_BASE_URL);
    }
}
