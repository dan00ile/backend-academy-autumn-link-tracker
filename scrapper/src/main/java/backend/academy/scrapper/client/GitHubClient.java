package backend.academy.scrapper.client;

import backend.academy.scrapper.ScrapperConfig;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpHeaders;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import java.util.Map;

@Service
public class GitHubClient implements ExternalApiClient {
    private static final Logger logger = LoggerFactory.getLogger(GitHubClient.class);
    private final WebClient webClient;

    public GitHubClient(ScrapperConfig scrapperConfig) {
        String token = scrapperConfig.github().token();
        this.webClient = WebClient.builder()
            .baseUrl(scrapperConfig.github().baseUrl())
            .defaultHeader(HttpHeaders.AUTHORIZATION, token.isEmpty() ? "" : "Bearer " + token)
            .build();
        logger.info("GitHubClient initialized with baseUrl: {} and token provided: {}",
            scrapperConfig.github().baseUrl(), !token.isEmpty());
    }

    @Override
    public String getLastUpdated(String url) {
        String[] parts = url.split("github.com/")[1].split("/");
        String repoPath = "/repos/" + parts[0] + "/" + parts[1];
        return webClient.get()
            .uri(repoPath)
            .retrieve()
            .bodyToMono(Map.class)
            .map(response -> (String) response.get("updated_at"))
            .block();
    }
}
