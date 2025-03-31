package backend.academy.scrapper.client;

import backend.academy.scrapper.dto.StackOverflowQuestion;
import backend.academy.scrapper.dto.StackOverflowResponse;
import backend.academy.scrapper.exception.InvalidLinkException;
import backend.academy.scrapper.exception.NoResponceException;
import java.time.Instant;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatusCode;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;

@Slf4j
@Service
public class StackOverflowClient implements ExternalApiClient {
    private static final String INVALID_LINK_MESSAGE = "Некорректная или неподдерживаемая ссылка";
    private final WebClient webClient;

    public StackOverflowClient(WebClient stackOverflowWebClient) {
        this.webClient = stackOverflowWebClient;
    }

    public String extractQuestionId(String url) {
        String regex = ".*/questions/(\\d+).*";
        Pattern pattern = Pattern.compile(regex);
        Matcher matcher = pattern.matcher(url);

        if (!matcher.matches()) {
            throw new InvalidLinkException(INVALID_LINK_MESSAGE);
        }

        return matcher.group(1);
    }

    @Override
    public String getLastUpdated(String url) {
        String id = extractQuestionId(url);
        return webClient
                .get()
                .uri(uriBuilder -> uriBuilder
                        .path("/questions/{id}")
                        .queryParam("site", "stackoverflow")
                        .build(id))
                .retrieve()
                .onStatus(HttpStatusCode::is4xxClientError, response -> {
                    throw new InvalidLinkException(INVALID_LINK_MESSAGE);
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
                    return DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")
                            .withZone(ZoneId.systemDefault())
                            .format(instant);
                })
                .block();
    }
}
