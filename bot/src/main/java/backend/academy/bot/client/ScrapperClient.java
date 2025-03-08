package backend.academy.bot.client;

import backend.academy.bot.dto.AddLinkRequest;
import backend.academy.bot.dto.LinkResponse;
import backend.academy.bot.dto.ListLinksResponse;
import backend.academy.bot.dto.RemoveLinkRequest;
import java.util.List;
import backend.academy.bot.exception.InvalidLinkException;
import backend.academy.bot.exception.NoResponceException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;

@Slf4j
@Service
public class ScrapperClient {
    private final WebClient webClient;

    public ScrapperClient(WebClient.Builder webClientBuilder, @Value("${scrapper.base-url}") String baseUrl) {
        this.webClient = webClientBuilder.baseUrl(baseUrl).build();
    }

    public void registerChat(long chatId) {
        webClient
                .post()
                .uri("/tg-chat/{id}", chatId)
                .retrieve()
                .onStatus(HttpStatusCode::is4xxClientError, response -> {
                    String errorMessage = "Ошибка при регистрации чата, некорректный запрос: " + chatId;
                    log.atError()
                            .setMessage("Ошибка 4xx при регистрации чата")
                            .addKeyValue("chatID", chatId)
                            .addKeyValue("status", response.statusCode().toString())
                            .addKeyValue("errorMessage", errorMessage)
                            .log();
                    return Mono.error(new InvalidLinkException(errorMessage));
                })
                .onStatus(HttpStatusCode::is5xxServerError, response -> {
                    String errorMessage = "Ошибка на сервере при регистрации чата: " + chatId;
                    log.atError()
                            .setMessage("Ошибка 5xx при регистрации чата")
                            .addKeyValue("chatID", chatId)
                            .addKeyValue("status", response.statusCode().toString())
                            .addKeyValue("errorMessage", errorMessage)
                            .log();
                    return Mono.error(new NoResponceException(errorMessage));
                })
                .bodyToMono(Void.class)
                .doOnError(e -> log.atError()
                        .setMessage("Ошибка при регистрации чата")
                        .addKeyValue("chatID", chatId)
                        .addKeyValue("errorMessage", e.getMessage())
                        .log())
                .block();
    }

    public void addLink(long chatId, String link, List<String> tags, List<String> filters) {
        AddLinkRequest request = new AddLinkRequest(link, tags, filters);
        try {
            webClient
                    .post()
                    .uri("/links")
                    .header("Tg-Chat-Id", String.valueOf(chatId))
                    .contentType(MediaType.APPLICATION_JSON)
                    .bodyValue(request)
                    .retrieve()
                    .onStatus(HttpStatusCode::is4xxClientError, response -> {
                        String errorMessage =
                                "Некорректная или неподдерживаемая ссылка (возможно, она уже добавлена): " + link;
                        log.atError()
                                .setMessage("Ошибка 4xx при добавлении ссылки")
                                .addKeyValue("chatID", chatId)
                                .addKeyValue("url", link)
                                .addKeyValue("status", response.statusCode().toString())
                                .addKeyValue("errorMessage", errorMessage)
                                .log();
                        return Mono.error(new InvalidLinkException(errorMessage));
                    })
                    .onStatus(HttpStatusCode::is5xxServerError, response -> {
                        String errorMessage = "Ошибка на сервере при добавлении ссылки: " + link;
                        log.atError()
                                .setMessage("Ошибка 5xx при добавлении ссылки")
                                .addKeyValue("chatID", chatId)
                                .addKeyValue("url", link)
                                .addKeyValue("status", response.statusCode().toString())
                                .addKeyValue("errorMessage", errorMessage)
                                .log();
                        return Mono.error(new NoResponceException(errorMessage));
                    })
                    .bodyToMono(LinkResponse.class)
                    .block();
        } catch (Exception e) {
            log.atInfo()
                    .setMessage("Не удалось добавить ссылку")
                    .addKeyValue("chatID", chatId)
                    .addKeyValue("url", link)
                    .addKeyValue("errorMessage", e.getMessage())
                    .log();
            throw e;
        }
    }

    public void removeLink(long chatId, String link) {
        RemoveLinkRequest request = new RemoveLinkRequest(link);
        webClient
                .method(HttpMethod.DELETE)
                .uri("/links")
                .header("Tg-Chat-Id", String.valueOf(chatId))
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(request)
                .retrieve()
                .onStatus(HttpStatusCode::is4xxClientError, response -> {
                    String errorMessage = "Ошибка удаления ссылки: " + link;
                    log.atError()
                            .setMessage("Ошибка 4xx при удалении ссылки")
                            .addKeyValue("chatID", chatId)
                            .addKeyValue("url", link)
                            .addKeyValue("status", response.statusCode().toString())
                            .addKeyValue("errorMessage", errorMessage)
                            .log();
                    return Mono.error(new InvalidLinkException(errorMessage));
                })
                .onStatus(HttpStatusCode::is5xxServerError, response -> {
                    String errorMessage = "Ошибка на сервере при удалении ссылки: " + link;
                    log.atError()
                            .setMessage("Ошибка 5xx при удалении ссылки")
                            .addKeyValue("chatID", chatId)
                            .addKeyValue("url", link)
                            .addKeyValue("status", response.statusCode().toString())
                            .addKeyValue("errorMessage", errorMessage)
                            .log();
                    return Mono.error(new NoResponceException(errorMessage));
                })
                .bodyToMono(LinkResponse.class)
                .doOnError(e -> log.atError()
                        .setMessage("Ошибка при удалении ссылки")
                        .addKeyValue("chatID", chatId)
                        .addKeyValue("url", link)
                        .addKeyValue("errorMessage", e.getMessage())
                        .log())
                .block();
    }

    public ListLinksResponse getLinks(long chatId) {
        return webClient
                .get()
                .uri("/links")
                .header("Tg-Chat-Id", String.valueOf(chatId))
                .accept(MediaType.APPLICATION_JSON)
                .retrieve()
                .onStatus(HttpStatusCode::is4xxClientError, response -> {
                    String errorMessage = "Ошибка при получении ссылок для чата: " + chatId;
                    log.atError()
                            .setMessage("Ошибка 4xx при получении ссылок")
                            .addKeyValue("chatID", chatId)
                            .addKeyValue("status", response.statusCode().toString())
                            .addKeyValue("errorMessage", errorMessage)
                            .log();
                    return Mono.error(new InvalidLinkException(errorMessage));
                })
                .onStatus(HttpStatusCode::is5xxServerError, response -> {
                    String errorMessage = "Ошибка на сервере при получении ссылок для чата: " + chatId;
                    log.atError()
                            .setMessage("Ошибка 5xx при получении ссылок")
                            .addKeyValue("chatID", chatId)
                            .addKeyValue("status", response.statusCode().toString())
                            .addKeyValue("errorMessage", errorMessage)
                            .log();
                    return Mono.error(new NoResponceException(errorMessage));
                })
                .bodyToMono(ListLinksResponse.class)
                .doOnError(e -> log.atError()
                        .setMessage("Ошибка при получении ссылок")
                        .addKeyValue("chatID", chatId)
                        .addKeyValue("errorMessage", e.getMessage())
                        .log())
                .block();
    }
}
