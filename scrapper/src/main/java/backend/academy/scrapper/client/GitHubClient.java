package backend.academy.scrapper.client;

import backend.academy.scrapper.config.SystemConstants;
import backend.academy.scrapper.dto.GitHubChange;
import backend.academy.scrapper.dto.GitHubIssue;
import backend.academy.scrapper.exception.InvalidLinkException;
import backend.academy.scrapper.exception.NoResponceException;
import java.net.URI;
import java.net.URISyntaxException;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatusCode;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;

@Slf4j
@Service
public class GitHubClient implements ExternalApiClient {
    private static final String INVALID_LINK_MESSAGE = "Некорректная или неподдерживаемая ссылка";
    private final WebClient webClient;

    public GitHubClient(WebClient gitHubWebClient) {
        this.webClient = gitHubWebClient;
    }

    @Override
    public LocalDateTime getLastUpdated(String url) {
        log.atDebug()
            .setMessage("Fetching last updated date for URL:")
            .addKeyValue("url", url)
            .log();

        String repoPath = extractRepoPath(url);

        return webClient
            .get()
            .uri(repoPath)
            .retrieve()
            .onStatus(
                HttpStatusCode::is4xxClientError,
                response -> Mono.error(new InvalidLinkException(INVALID_LINK_MESSAGE)))
            .onStatus(HttpStatusCode::is5xxServerError, response -> {
                String errorMessage = "Сервер GitHub недоступен";
                throw new NoResponceException(errorMessage);
            })
            .bodyToMono(Map.class)
            .map(response -> {
                String updatedAt = (String) response.get("updated_at");
                return LocalDateTime.parse(updatedAt, DateTimeFormatter.ISO_DATE_TIME);
            }).block();
    }

    public String extractRepoPath(String url) {
        try {
            URI uri = new URI(url);
            String host = uri.getHost();
            if (!host.equals(SystemConstants.GITHUB_HOST)) {
                throw new InvalidLinkException(INVALID_LINK_MESSAGE);
            }
            String path = uri.getPath();
            String[] parts = path.split("/");
            if (parts.length < 3) {
                throw new InvalidLinkException(INVALID_LINK_MESSAGE);
            }
            return "/repos/" + parts[1] + "/" + parts[2];
        } catch (URISyntaxException | ArrayIndexOutOfBoundsException e) {
            log.atError()
                .setMessage("Invalid GitHub URL format")
                .addKeyValue("url", url)
                .log();
            throw new InvalidLinkException(INVALID_LINK_MESSAGE);
        }
    }

    public List<GitHubChange> getNewChanges(String url, LocalDateTime since) {
        String repoPath = extractRepoPath(url);
        String sinceStr = since.atZone(ZoneId.of("UTC")).format(DateTimeFormatter.ISO_INSTANT);

        List<GitHubIssue> issues = webClient.get()
            .uri(repoPath + "/issues?since={since}&state=all", sinceStr)
            .retrieve()
            .bodyToFlux(GitHubIssue.class)
            .collectList()
            .block();

        List<GitHubChange> changes = new ArrayList<>();

        if (issues != null) {
            for (GitHubIssue issue : issues) {
                LocalDateTime createdAt = LocalDateTime.parse(issue.createdAt(), DateTimeFormatter.ISO_DATE_TIME);
                if (createdAt.isAfter(since)) {
                    String type = issue.pullRequest() != null ? "pull_request" : "issue";
                    String title = issue.title();
                    String username = issue.user().login();
                    String preview = issue.body() != null && !issue.body().isEmpty() ?
                        issue.body().length() > 200 ? issue.body().substring(0, 200) : issue.body() :
                        "";
                    changes.add(new GitHubChange(type, title, username, createdAt, preview));
                }
            }
        }

        return changes;
    }
}
