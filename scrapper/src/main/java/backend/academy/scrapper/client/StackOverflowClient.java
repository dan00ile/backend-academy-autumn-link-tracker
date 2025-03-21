package backend.academy.scrapper.client;

import backend.academy.scrapper.dto.StackOverflowQuestion;
import backend.academy.scrapper.dto.StackOverflowResponse;
import backend.academy.scrapper.exception.InvalidLinkException;
import backend.academy.scrapper.exception.NoResponceException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatusCode;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import java.time.Instant;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Slf4j
@Service
public class StackOverflowClient implements ExternalApiClient {
    private final WebClient webClient;

    public StackOverflowClient(WebClient stackOverflowWebClient) {
        this.webClient = stackOverflowWebClient;
    }

    public String extractQuestionId(String url) {
        String regex = ".*/questions/(\\d+).*";
        Pattern pattern = Pattern.compile(regex);
        Matcher matcher = pattern.matcher(url);

        if (!matcher.matches()) {
            throw new InvalidLinkException("Некорректный формат ссылки: " + url);
        }

        return matcher.group(1);
    }

    @Override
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
            .bodyToMono(StackOverflowResponse.class)
            .map(response -> {
                StackOverflowQuestion question = response.items().getFirst();
                int lastActivityDate = question.lastActivityDate();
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
