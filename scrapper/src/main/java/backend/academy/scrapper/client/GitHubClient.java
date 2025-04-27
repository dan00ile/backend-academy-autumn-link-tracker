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
                        String errorMsg = INVALID_LINK_MESSAGE + ". Ответ сервера: " + body;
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
                log.info("У url {} найдено {} issues", url, issues.size());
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


    public static void main(String[] args) {
        // Инициализация WebClient для GitHub API
        WebClient webClient = WebClient.builder()
            .baseUrl("https://api.github.com")
            .defaultHeader("Accept", "application/vnd.github.v3+json")
            .defaultHeader("User-Agent", "Mozilla/5.0")
            .build();

        // Создание экземпляра GitHubClient
        GitHubClient gitHubClient = new GitHubClient(webClient);

        // Тестовая ссылка на issue
        String testUrl = "https://github.com/dan00ile/GalaChess";

        try {
            // Модифицированный вызов getLastUpdated с обработкой ошибок
            try {
                LocalDateTime lastUpdated = gitHubClient.getLastUpdated(testUrl);
                System.out.println("Последнее обновление репозитория: " + lastUpdated);
            } catch (InvalidLinkException e) {
                // Для демонстрации - делаем запрос вручную чтобы получить тело ошибки
                System.err.println("Поймана InvalidLinkException: " + e.getMessage());

                String repoPath = gitHubClient.extractRepoPath(testUrl);
                webClient.get()
                    .uri(repoPath)
                    .retrieve()
                    .onStatus(HttpStatusCode::is4xxClientError, response -> {
                        return response.bodyToMono(String.class)
                            .flatMap(body -> {
                                System.err.println("Тело ответа сервера при ошибке 4xx:\n" + body);
                                return Mono.error(new InvalidLinkException(INVALID_LINK_MESSAGE));
                            });
                    })
                    .bodyToMono(Map.class)
                    .block();
            }

            // Проверка метода getNewChanges (с since = 24 часа назад)
            try {
                LocalDateTime since = LocalDateTime.now().minusDays(1);
                List<GitHubChange> changes = gitHubClient.getNewChanges(testUrl, since);

                System.out.println("\nИзменения с " + since + ":");
                changes.forEach(change ->
                    System.out.printf(
                        "[%s] %s от %s: %s%nКраткое описание: %s%n%n",
                        change.type(),
                        change.title(),
                        change.username(),
                        change.creationTime(),
                        change.preview()
                    )
                );
            } catch (InvalidLinkException e) {
                System.err.println("Ошибка при получении изменений: " + e.getMessage());
            }
        } catch (Exception e) {
            System.err.println("Неожиданная ошибка: " + e.getMessage());
            e.printStackTrace();
        }
    }
}
