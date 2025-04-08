package backend.academy.scrapper.client;

import backend.academy.scrapper.config.SystemConstants;
import backend.academy.scrapper.exception.InvalidLinkException;
import backend.academy.scrapper.exception.NoResponceException;
import java.net.URI;
import java.net.URISyntaxException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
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
}
