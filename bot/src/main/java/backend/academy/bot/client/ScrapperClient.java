package backend.academy.bot.client;

import backend.academy.bot.dto.AddLinkRequest;
import backend.academy.bot.dto.CreateTagRequest;
import backend.academy.bot.dto.LinkResponse;
import backend.academy.bot.dto.LinksResponse;
import backend.academy.bot.dto.RemoveLinkRequest;
import backend.academy.bot.dto.TagResponse;
import backend.academy.bot.exception.InvalidLinkException;
import backend.academy.bot.exception.NoResponceException;
import backend.academy.bot.exception.TagAlreadyExistsException;
import backend.academy.bot.exception.TagNotFoundException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.io.IOException;
import java.util.List;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.core.ParameterizedTypeReference;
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
        webClient
                .post()
                .uri("/tg-chat/{id}", chatId)
                .retrieve()
                .onStatus(HttpStatusCode::is4xxClientError, response -> {
                    log.error("Ошибка 4xx при регистрации чата: {}", chatId);
                    return response.bodyToMono(String.class)
                            .flatMap(body -> Mono.error(new InvalidLinkException("Ошибка регистрации: " + body)));
                })
                .onStatus(HttpStatusCode::is5xxServerError, response -> {
                    log.error("Ошибка 5xx при регистрации чата: {}", chatId);
                    return response.bodyToMono(String.class)
                            .flatMap(body -> Mono.error(new NoResponceException("Серверная ошибка: " + body)));
                })
                .bodyToMono(Void.class)
                .block();
    }

    @CacheEvict(value = "links", key = "#chatId")
    public void addLink(long chatId, String link, List<String> tags, List<String> filters) {
        AddLinkRequest request = new AddLinkRequest(link, tags, filters);

        webClient
                .post()
                .uri("/links")
                .header("Tg-Chat-Id", String.valueOf(chatId))
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(request)
                .retrieve()
                .onStatus(HttpStatusCode::is4xxClientError, response -> {
                    log.error("Ошибка 4xx при добавлении ссылки: {}", link);
                    return response.bodyToMono(String.class).flatMap(body -> {
                        try {
                            JsonNode jsonNode = new ObjectMapper().readTree(body);
                            String errorDescription =
                                    jsonNode.get("description").asText();
                            return Mono.error(new InvalidLinkException(errorDescription));
                        } catch (IOException e) {
                            return Mono.error(new InvalidLinkException("Некорректная ссылка"));
                        }
                    });
                })
                .onStatus(HttpStatusCode::is5xxServerError, response -> {
                    log.error("Ошибка 5xx при добавлении ссылки: {}", link);
                    return response.bodyToMono(String.class)
                            .flatMap(body -> Mono.error(new NoResponceException("Ошибка сервера: " + body)));
                })
                .bodyToMono(LinkResponse.class)
                .block();
    }

    @CacheEvict(value = "links", key = "#chatId")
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
                            .flatMap(body -> Mono.error(new InvalidLinkException("Некорректная ссылка: " + body)));
                })
                .onStatus(HttpStatusCode::is5xxServerError, response -> {
                    log.error("Ошибка 5xx при удалении ссылки: {}", link);
                    return response.bodyToMono(String.class)
                            .flatMap(body -> Mono.error(new NoResponceException("Ошибка сервера: " + body)));
                })
                .bodyToMono(LinkResponse.class)
                .block();
    }

    @Cacheable(value = "links", key = "#chatId")
    public LinksResponse getLinks(long chatId) {
        log.info("Запрос списка ссылок для чата {} (не из кэша)", chatId);
        return webClient
                .get()
                .uri("/links")
                .header("Tg-Chat-Id", String.valueOf(chatId))
                .accept(MediaType.APPLICATION_JSON)
                .retrieve()
                .onStatus(HttpStatusCode::is4xxClientError, response -> {
                    log.error("Ошибка 4xx при получении ссылок для чата: {}", chatId);
                    return response.bodyToMono(String.class)
                            .flatMap(body -> Mono.error(new InvalidLinkException("Ошибка регистрации: " + body)));
                })
                .onStatus(HttpStatusCode::is5xxServerError, response -> {
                    log.error("Ошибка 5xx при получении ссылок для чата: {}", chatId);
                    return response.bodyToMono(String.class)
                            .flatMap(body -> Mono.error(new NoResponceException("Серверная ошибка: " + body)));
                })
                .bodyToMono(LinksResponse.class)
                .block();
    }

    public TagResponse createTag(long chatId, String tagName) {
        CreateTagRequest request = new CreateTagRequest(tagName);

        return webClient
                .post()
                .uri("/tags/chat")
                .header("Tg-Chat-Id", String.valueOf(chatId))
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(request)
                .retrieve()
                .onStatus(HttpStatusCode::is4xxClientError, response -> {
                    log.error("Ошибка 4xx при создании тега: {}", tagName);
                    return response.bodyToMono(String.class).flatMap(body -> {
                        try {
                            JsonNode jsonNode = new ObjectMapper().readTree(body);
                            String errorDescription =
                                    jsonNode.get("description").asText();
                            if (body.contains("уже существует")) {
                                return Mono.error(new TagAlreadyExistsException(errorDescription));
                            }
                            return Mono.error(new InvalidLinkException(errorDescription));
                        } catch (IOException e) {
                            return Mono.error(new InvalidLinkException("Ошибка при создании тега"));
                        }
                    });
                })
                .onStatus(HttpStatusCode::is5xxServerError, response -> {
                    log.error("Ошибка 5xx при создании тега: {}", tagName);
                    return response.bodyToMono(String.class)
                            .flatMap(body -> Mono.error(new NoResponceException("Ошибка сервера: " + body)));
                })
                .bodyToMono(TagResponse.class)
                .block();
    }

    public List<TagResponse> getAllTags(long chatId) {
        return webClient
                .get()
                .uri("/tags/chat")
                .header("Tg-Chat-Id", String.valueOf(chatId))
                .accept(MediaType.APPLICATION_JSON)
                .retrieve()
                .onStatus(HttpStatusCode::is4xxClientError, response -> {
                    log.error("Ошибка 4xx при получении тегов для чата: {}", chatId);
                    return response.bodyToMono(String.class)
                            .flatMap(body -> Mono.error(new InvalidLinkException("Ошибка получения тегов: " + body)));
                })
                .onStatus(HttpStatusCode::is5xxServerError, response -> {
                    log.error("Ошибка 5xx при получении тегов для чата: {}", chatId);
                    return response.bodyToMono(String.class)
                            .flatMap(body -> Mono.error(new NoResponceException("Ошибка сервера: " + body)));
                })
                .bodyToMono(new ParameterizedTypeReference<List<TagResponse>>() {})
                .block();
    }

    public List<TagResponse> getTagsForLink(long chatId, long linkId) {
        try {
            return webClient
                    .get()
                    .uri("/tags/link/{linkId}", linkId)
                    .header("Tg-Chat-Id", String.valueOf(chatId))
                    .accept(MediaType.APPLICATION_JSON)
                    .retrieve()
                    .onStatus(HttpStatusCode::is4xxClientError, response -> {
                        log.error("Ошибка 4xx при получении тегов для ссылки: {}", linkId);
                        return response.bodyToMono(String.class)
                                .flatMap(body ->
                                        Mono.error(new InvalidLinkException("Ошибка получения тегов: " + body)));
                    })
                    .onStatus(HttpStatusCode::is5xxServerError, response -> {
                        log.error("Ошибка 5xx при получении тегов для ссылки: {}", linkId);
                        return response.bodyToMono(String.class)
                                .flatMap(body -> Mono.error(new NoResponceException("Ошибка сервера: " + body)));
                    })
                    .bodyToMono(new ParameterizedTypeReference<List<TagResponse>>() {})
                    .block();
        } catch (Exception e) {
            log.error("Неожиданная ошибка при получении тегов для ссылки {}: {}", linkId, e.getMessage());
            throw new NoResponceException("Сервер недоступен");
        }
    }

    public List<TagResponse> getAvailableTags(long chatId, long linkId) {
        try {
            return webClient
                    .get()
                    .uri("/tags/link/{linkId}/available", linkId)
                    .header("Tg-Chat-Id", String.valueOf(chatId))
                    .accept(MediaType.APPLICATION_JSON)
                    .retrieve()
                    .onStatus(HttpStatusCode::is4xxClientError, response -> {
                        log.error(" Ошибка 4xx при получении доступных тегов для ссылки: {}", linkId);
                        return response.bodyToMono(String.class)
                                .flatMap(body ->
                                        Mono.error(new InvalidLinkException("Ошибка получения тегов: " + body)));
                    })
                    .onStatus(HttpStatusCode::is5xxServerError, response -> {
                        log.error("Ошибка 5xx при получении доступных тегов для ссылки: {}", linkId);
                        return response.bodyToMono(String.class)
                                .flatMap(body -> Mono.error(new NoResponceException("Ошибка сервера: " + body)));
                    })
                    .bodyToMono(new ParameterizedTypeReference<List<TagResponse>>() {})
                    .block();
        } catch (Exception e) {
            log.error("Неожиданная ошибка при получении доступных тегов для ссылки {}: {}", linkId, e.getMessage());
            throw new NoResponceException("Сервер недоступен");
        }
    }

    public void addTagToLink(long chatId, long linkId, long tagId) {
        webClient
                .post()
                .uri("/tags/link/{linkId}/tag/{tagId}", linkId, tagId)
                .header("Tg-Chat-Id", String.valueOf(chatId))
                .retrieve()
                .onStatus(HttpStatusCode::is4xxClientError, response -> {
                    log.error("Ошибка 4xx при добавлении тега {} к ссылке {}", tagId, linkId);
                    return response.bodyToMono(String.class).flatMap(body -> {
                        if (body.contains("не найден")) {
                            return Mono.error(new TagNotFoundException("Тег или ссылка не найдены"));
                        }
                        return Mono.error(new InvalidLinkException("Ошибка добавления тега: " + body));
                    });
                })
                .onStatus(HttpStatusCode::is5xxServerError, response -> {
                    log.error("Ошибка 5xx при добавлении тега {} к ссылке {}", tagId, linkId);
                    return response.bodyToMono(String.class)
                            .flatMap(body -> Mono.error(new NoResponceException("Ошибка сервера: " + body)));
                })
                .bodyToMono(Void.class)
                .block();
    }

    public void removeTagFromLink(long chatId, long linkId, long tagId) {
        webClient
                .method(HttpMethod.DELETE)
                .uri("/tags/link/{linkId}/tag/{tagId}", linkId, tagId)
                .header("Tg-Chat-Id", String.valueOf(chatId))
                .retrieve()
                .onStatus(HttpStatusCode::is4xxClientError, response -> {
                    log.error("Ошибка 4xx при удалении тега {} у ссылки {}", tagId, linkId);
                    return response.bodyToMono(String.class).flatMap(body -> {
                        if (body.contains("не найден")) {
                            return Mono.error(new TagNotFoundException("Тег или ссылка не найдены"));
                        }
                        return Mono.error(new InvalidLinkException("Ошибка удаления тега: " + body));
                    });
                })
                .onStatus(HttpStatusCode::is5xxServerError, response -> {
                    log.error("Ошибка 5xx при удалении тега {} у ссылки {}", tagId, linkId);
                    return response.bodyToMono(String.class)
                            .flatMap(body -> Mono.error(new NoResponceException("Ошибка сервера: " + body)));
                })
                .bodyToMono(Void.class)
                .block();
    }
}
