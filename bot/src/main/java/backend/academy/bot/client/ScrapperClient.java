package backend.academy.bot.client;

import backend.academy.bot.dto.AddLinkRequest;
import backend.academy.bot.dto.LinkResponse;
import backend.academy.bot.dto.LinksResponse;
import backend.academy.bot.dto.RemoveLinkRequest;
import backend.academy.bot.exception.InvalidLinkException;
import backend.academy.bot.exception.NoResponceException;
import java.util.List;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;

@Slf4j
@Service
@RequiredArgsConstructor
public class ScrapperClient {
    private final WebClient webClient;

    public void registerChat(long chatId) {
        webClient.post()
            .uri("/tg-chat/{id}", chatId)
            .retrieve()
            .onStatus(HttpStatusCode::is4xxClientError, response -> {
                log.error("Ошибка 4xx при регистрации чата: {}", chatId);
                return response.bodyToMono(String.class)
                    .flatMap(body -> Mono.error(new InvalidLinkException(
                        "Ошибка регистрации: " + body
                    )));
            })
            .onStatus(HttpStatusCode::is5xxServerError, response -> {
                log.error("Ошибка 5xx при регистрации чата: {}", chatId);
                return response.bodyToMono(String.class)
                    .flatMap(body -> Mono.error(new NoResponceException(
                        "Серверная ошибка: " + body
                    )));
            })
            .bodyToMono(Void.class)
            .block();
    }

    public void addLink(long chatId, String link, List<String> tags, List<String> filters) {
        AddLinkRequest request = new AddLinkRequest(link, tags, filters);

        webClient.post()
            .uri("/links")
            .header("Tg-Chat-Id", String.valueOf(chatId))
            .contentType(MediaType.APPLICATION_JSON)
            .bodyValue(request)
            .retrieve()
            .onStatus(HttpStatusCode::is4xxClientError, response -> {
                log.error("Ошибка 4xx при добавлении ссылки: {}", link);
                return response.bodyToMono(String.class)
                    .flatMap(body -> Mono.error(new InvalidLinkException(
                        "Некорректная ссылка: " + body
                    )));
            })
            .onStatus(HttpStatusCode::is5xxServerError, response -> {
                log.error("Ошибка 5xx при добавлении ссылки: {}", link);
                return response.bodyToMono(String.class)
                    .flatMap(body -> Mono.error(new NoResponceException(
                        "Ошибка сервера: " + body
                    )));
            })
            .bodyToMono(LinkResponse.class)
            .block();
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
                log.error("Ошибка 4xx при удалении ссылки: {}", link);
                return response.bodyToMono(String.class)
                    .flatMap(body -> Mono.error(new InvalidLinkException(
                        "Некорректная ссылка: " + body
                    )));
            })
            .onStatus(HttpStatusCode::is5xxServerError, response -> {
                log.error("Ошибка 5xx при удалении ссылки: {}", link);
                return response.bodyToMono(String.class)
                    .flatMap(body -> Mono.error(new NoResponceException(
                        "Ошибка сервера: " + body
                    )));
            })
            .bodyToMono(LinkResponse.class)
            .block();
    }

    public LinksResponse getLinks(long chatId) {
        return webClient
            .get()
            .uri("/links")
            .header("Tg-Chat-Id", String.valueOf(chatId))
            .accept(MediaType.APPLICATION_JSON)
            .retrieve()
            .onStatus(HttpStatusCode::is4xxClientError, response -> {
                log.error("Ошибка 4xx при получении ссылок для чата: {}", chatId);
                return response.bodyToMono(String.class)
                    .flatMap(body -> Mono.error(new InvalidLinkException(
                        "Ошибка регистрации: " + body
                    )));
            })
            .onStatus(HttpStatusCode::is5xxServerError, response -> {
                log.error("Ошибка 5xx при получении ссылок для чата: {}", chatId);
                return response.bodyToMono(String.class)
                    .flatMap(body -> Mono.error(new NoResponceException(
                        "Серверная ошибка: " + body
                    )));
            })
            .bodyToMono(LinksResponse.class)
            .block();
    }
}
