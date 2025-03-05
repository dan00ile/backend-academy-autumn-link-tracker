package backend.academy.bot.client;

import backend.academy.bot.dto.AddLinkRequest;
import backend.academy.bot.dto.LinkResponse;
import backend.academy.bot.dto.ListLinksResponse;
import backend.academy.bot.dto.RemoveLinkRequest;
import backend.academy.bot.exception.InvalidLinkException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import java.util.List;

@Service
public class ScrapperClient {
    private static final Logger logger = LoggerFactory.getLogger(ScrapperClient.class);
    private final WebClient webClient;

    public ScrapperClient(WebClient.Builder webClientBuilder, @Value("${scrapper.base-url}") String baseUrl) {
        this.webClient = webClientBuilder.baseUrl(baseUrl).build();
    }

    public void registerChat(long chatId) {
        webClient.post()
            .uri("/tg-chat/{id}", chatId)
            .retrieve()
            .bodyToMono(Void.class)
            .block();
    }

    public LinkResponse addLink(long chatId, String link, List<String> tags, List<String> filters) {
        AddLinkRequest request = new AddLinkRequest(link, tags, filters);
        try {
            return webClient.post()
                .uri("/links")
                .header("Tg-Chat-Id", String.valueOf(chatId))
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(request)
                .retrieve()
                .onStatus(HttpStatusCode::is4xxClientError, response -> {
                    String errorMessage = "Некорректная ссылка, сервер вернул ошибку: " + response.statusCode();
                    throw new InvalidLinkException(errorMessage);
                })
                .bodyToMono(LinkResponse.class)
                .block();
        } catch (InvalidLinkException e) {
            logger.error("Failed to add link",
                "chat_id", chatId,
                "link", link,
                "error_message", e.getMessage()
            );
            throw e;
        }
    }

    public LinkResponse removeLink(long chatId, String link) {
        RemoveLinkRequest request = new RemoveLinkRequest(link);
        return webClient.method(HttpMethod.DELETE)
            .uri("/links")
            .header("Tg-Chat-Id", String.valueOf(chatId))
            .contentType(MediaType.APPLICATION_JSON)
            .bodyValue(request)
            .retrieve()
            .bodyToMono(LinkResponse.class)
            .block();
    }

    public ListLinksResponse getLinks(long chatId) {
        return webClient.get()
            .uri("/links")
            .header("Tg-Chat-Id", String.valueOf(chatId))
            .accept(MediaType.APPLICATION_JSON)
            .retrieve()
            .bodyToMono(ListLinksResponse.class)
            .block();
    }
}
