package backend.academy.scrapper.client;

import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import java.util.List;
import java.util.Map;

@Service
public class StackOverflowClient implements ExternalApiClient {
    private final WebClient webClient;

    public StackOverflowClient(WebClient.Builder webClientBuilder) {
        this.webClient = webClientBuilder.baseUrl("https://api.stackexchange.com/2.3").build();
    }
    @Override
    public String getLastUpdated(String url) {
        String id = url.split("/questions/")[1].split("/")[0];
        return webClient.get()
            .uri(uriBuilder -> uriBuilder
                .path("/questions/{id}")
                .queryParam("site", "stackoverflow")
                .build(id))
            .retrieve()
            .bodyToMono(Map.class)
            .map(response -> {
                List<Map<String, Object>> items = (List<Map<String, Object>>) response.get("items");
                Map<String, Object> item = items.get(0);
                return String.valueOf(item.get("last_activity_date"));
            })
            .block();
    }
}
