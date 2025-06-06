package backend.academy.scrapper.client;

import backend.academy.scrapper.config.SystemConstants;
import backend.academy.scrapper.dto.GitHubChange;
import backend.academy.scrapper.dto.GitHubIssue;
import backend.academy.scrapper.dto.GitHubUrlRequest;
import backend.academy.scrapper.exception.InvalidLinkException;
import backend.academy.scrapper.exception.NoResponceException;
import backend.academy.scrapper.service.ValidationService;
import java.net.URI;
import java.net.URISyntaxException;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.http.HttpStatusCode;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;

@Slf4j
@Service
public class GitHubClient implements ExternalApiClient {
    private static final String INVALID_LINK_MESSAGE = "Некорректная или неподдерживаемая ссылка";
    private final WebClient webClient;
    private final ValidationService validationService;

    public GitHubClient(
        @Qualifier("gitHubWebClient") WebClient webClient,
        ValidationService validationService
    ) {
        this.webClient = webClient;
        this.validationService = validationService;
    }

    @Override
    public LocalDateTime getLastUpdated(String url) {
        log.atDebug()
            .setMessage("Fetching last updated date for URL:")
            .addKeyValue("url", url)
            .log();

        GitHubUrlRequest urlRequest = new GitHubUrlRequest(url);
        validationService.validateAndThrow(urlRequest);

        String repoPath = extractRepoPath(url);
        String issuesPath = repoPath + "/issues?sort=updated&direction=desc&per_page=1";
        log.info("Выполняем запрос к GitHub API по пути: {}", issuesPath);

        return webClient
            .get()
            .uri(issuesPath)
            .retrieve()
            .onStatus(
                HttpStatusCode::is4xxClientError,
                response -> response.bodyToMono(String.class)
                    .flatMap(body -> {
                        String errorMsg = INVALID_LINK_MESSAGE + " Ответ сервера: " + body;
                        return Mono.error(new InvalidLinkException(errorMsg));
                    }))
            .onStatus(HttpStatusCode::is5xxServerError, response -> response.bodyToMono(String.class)
                .flatMap(body -> {
                    String errorMsg = "Сервер GitHub недоступен. Ответ сервера: " + body;
                    return Mono.error(new NoResponceException(errorMsg));
                }))
            .bodyToFlux(GitHubIssue.class)
            .collectList()
            .map(issues -> {
                // Валидируем каждый полученный issue
                issues.forEach(validationService::validateAndThrow);

                log.info("У url {} найдено {} issues", url, issues.size());
                if (issues.isEmpty()) {
                    return LocalDateTime.now();
                }
                return issues.getFirst().updatedAt();
            })
            .block();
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
        GitHubUrlRequest urlRequest = new GitHubUrlRequest(url);
        validationService.validateAndThrow(urlRequest);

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
                validationService.validateAndThrow(issue);

                LocalDateTime createdAt = issue.createdAt();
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
