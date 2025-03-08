package backend.academy.scrapper.client;

import backend.academy.scrapper.ScrapperConfig;
import backend.academy.scrapper.exception.InvalidLinkException;
import backend.academy.scrapper.exception.NoResponceException;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpStatusCode;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import java.time.Instant;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Map;

@Service
public class StackOverflowClient implements ExternalApiClient {
    private final WebClient webClient;

    public StackOverflowClient(ScrapperConfig scrapperConfig) {
        String accessToken = scrapperConfig.stackOverflow().accessToken();
        String key = scrapperConfig.stackOverflow().key();
        this.webClient = WebClient.builder()
            .baseUrl(scrapperConfig.stackOverflow().baseUrl())
            .defaultUriVariables(Map.of(
                "key", key,
                "access_token", accessToken))
            .build();
    }

    @SuppressWarnings("surprisingBehavior")
    public String extractQuestionId(String url) {
        try {
            String[] parts = url.split("/questions/");
            if (parts.length < 2) {
                throw new InvalidLinkException("Некорректный формат ссылки: " + url);
            }

            String[] subParts = parts[1].split("/");
            if (subParts.length < 1) {
                throw new InvalidLinkException("Некорректный формат ссылки: " + url);
            }

            return subParts[0];
        } catch (Exception e) {
            throw new InvalidLinkException("Некорректный формат ссылки: " + url);
        }
    }

    @Override
    @SuppressWarnings("unchecked")
    public String getLastUpdated(String url) {
        String id = extractQuestionId(url);
        return webClient.get()
            .uri(uriBuilder -> uriBuilder
                .path("/questions/{id}")
                .queryParam("site", "stackoverflow")
                .build(id))
            .retrieve()
            .onStatus(HttpStatusCode::is4xxClientError, response -> {
                String errorMessage = "Некорректная или неподдерживаемая ссылка";
                throw new InvalidLinkException(errorMessage);
            })
            .onStatus(HttpStatusCode::is5xxServerError, response -> {
                String errorMessage = "Сервер StackOverflow недоступен";
                throw new NoResponceException(errorMessage);
            })
            .bodyToMono(new ParameterizedTypeReference<Map<String, Object>>() {})
            .map(response -> {
                List<Map<String, Object>> items = (List<Map<String, Object>>) response.get("items");
                Map<String, Object> item = items.get(0);
                int lastActivityDate = (int) item.get("last_activity_date");
                Instant instant = Instant.ofEpochSecond(lastActivityDate);
                return DateTimeFormatter
                    .ofPattern("yyyy-MM-dd HH:mm:ss")
                    .withZone(ZoneId.systemDefault())
                    .format(instant);
            })
            .block();
    }

/*
    public static void main(String[] args) {
        ScrapperConfig.GithubCredentials githubCredentials = new ScrapperConfig.GithubCredentials("https://api.github.com", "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");
        ScrapperConfig.StackOverflowCredentials stackOverflowCredentials = new ScrapperConfig.StackOverflowCredentials("https://api.stackexchange.com/2.3", "rl_3vMNShpoiJXdV4r69jfeEYQKC", "sW58CeUjqC58Gu1v8hZ2kA");
        ScrapperConfig scrapperConfig = new ScrapperConfig(githubCredentials , stackOverflowCredentials);
        StackOverflowClient stackOverflowClient = new StackOverflowClient(scrapperConfig);

        String url = "https://stackoverflow.com/questions/335190/showcasing-flex-tour-de-flex/79487468#79487468";

        String lastUpdated = stackOverflowClient.getLastUpdated(url);
        System.out.println("Last updated: " + lastUpdated);
    }

 */
}
