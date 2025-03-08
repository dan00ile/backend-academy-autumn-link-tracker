package backend.academy.scrapper.client;

import backend.academy.scrapper.ScrapperConfig;
import backend.academy.scrapper.exception.InvalidLinkException;
import backend.academy.scrapper.exception.NoResponceException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatusCode;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import java.net.URI;
import java.net.URISyntaxException;
import java.util.Map;

@Slf4j
@Service
public class GitHubClient implements ExternalApiClient {
    private final WebClient webClient;

    public GitHubClient(ScrapperConfig scrapperConfig) {
        String token = scrapperConfig.github().token();
        String baseUrl = scrapperConfig.github().baseUrl();
        this.webClient = WebClient.builder()
            .baseUrl(baseUrl)
            .defaultHeader(HttpHeaders.AUTHORIZATION, token.isEmpty() ? "" : "Bearer " + token)
            .build();
        log.atDebug().setMessage("GitHubClient initialized with baseUrl and token provided")
            .addKeyValue("token", token).addKeyValue("baseURL", baseUrl).log();
    }

    @Override
    public String getLastUpdated(String url) {
        log.atDebug().setMessage("Fetching last updated date for URL:")
            .addKeyValue("url", url).log();

        String repoPath = extractRepoPath(url);

        return webClient.get()
            .uri(repoPath)
            .retrieve()
            .onStatus(HttpStatusCode::is4xxClientError, response -> {
                String errorMessage = "Некорректная или неподдерживаемая ссылка";
                throw new InvalidLinkException(errorMessage);
            })
            .onStatus(HttpStatusCode::is5xxServerError, response -> {
                String errorMessage = "Сервер GitHub недоступен";
                throw new NoResponceException(errorMessage);
            })
            .bodyToMono(Map.class)
            .map(response -> (String) response.get("updated_at"))
            .block();
    }

    public String extractRepoPath(String url) {
        try {
            URI uri = new URI(url);
            String host = uri.getHost();
            if (!host.equals("github.com")) {
                throw new InvalidLinkException("Некорректная или неподдерживаемая ссылка");
            }
            String path = uri.getPath();
            String[] parts = path.split("/");
            if (parts.length < 3) {
                throw new InvalidLinkException("Некорректная или неподдерживаемая ссылка");
            }
            return "/repos/" + parts[1] + "/" + parts[2];
        } catch (URISyntaxException | ArrayIndexOutOfBoundsException e) {
            log.atError().setMessage("Invalid GitHub URL format")
                .addKeyValue("url", url).log();
            throw new InvalidLinkException("Некорректная или неподдерживаемая ссылка");
        }
    }

/*
    public static void main(String[] args) {
        ScrapperConfig.GithubCredentials githubCredentials = new ScrapperConfig.GithubCredentials("https://api.github.com", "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");
        ScrapperConfig.StackOverflowCredentials stackOverflowCredentials = new ScrapperConfig.StackOverflowCredentials("https://api.stackexchange.com/2.3", "rl_3vMNShpoiJXdV4r69jfeEYQKC", "sW58CeUjqC58Gu1v8hZ2kA");
        ScrapperConfig scrapperConfig = new ScrapperConfig(githubCredentials , stackOverflowCredentials);
        GitHubClient gitHubClient = new GitHubClient(scrapperConfig);

        String url = "https://github.com/dan00ile1/MISPIS/blob/master/.gitignore";

        String lastUpdated = gitHubClient.getLastUpdated(url);
        System.out.println("Last updated: " + lastUpdated);
    }

 */

}
