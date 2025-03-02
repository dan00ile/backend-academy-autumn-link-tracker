package backend.academy.scrapper.client;

import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import java.util.Map;

@Service
public class GitHubClient implements ExternalApiClient {
    private final WebClient webClient;

    public GitHubClient(WebClient.Builder webClientBuilder) {
        this.webClient = webClientBuilder.baseUrl("https://api.github.com").build();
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
