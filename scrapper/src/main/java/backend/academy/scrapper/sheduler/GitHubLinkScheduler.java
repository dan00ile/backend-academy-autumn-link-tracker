package backend.academy.scrapper.sheduler;

import backend.academy.scrapper.client.ExternalApiClient;
import backend.academy.scrapper.client.GitHubClient;
import backend.academy.scrapper.config.SystemConstants;
import backend.academy.scrapper.dto.Change;
import backend.academy.scrapper.service.ChatLinkService;
import backend.academy.scrapper.service.LinkService;
import backend.academy.scrapper.service.NotificationService;
import java.time.LocalDateTime;
import java.util.List;
import org.springframework.stereotype.Component;

@Component
public class GitHubLinkScheduler extends AbstractLinkScheduler {
    private final GitHubClient gitHubClient;

    public GitHubLinkScheduler(
            LinkService linkService,
            ChatLinkService chatLinkService,
            NotificationService notificationService,
            GitHubClient gitHubClient) {
        super(linkService, chatLinkService, notificationService);
        this.gitHubClient = gitHubClient;
    }

    @Override
    protected ExternalApiClient getClient() {
        return gitHubClient;
    }

    @Override
    public List<? extends Change> getChanges(String url, LocalDateTime since) {
        return gitHubClient.getNewChanges(url, since);
    }

    @Override
    public boolean supports(String url) {
        return url.contains(SystemConstants.GITHUB_HOST);
    }
}
