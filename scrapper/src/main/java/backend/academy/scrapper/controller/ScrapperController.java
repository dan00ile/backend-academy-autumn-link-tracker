package backend.academy.scrapper.controller;

import backend.academy.scrapper.dto.AddLinkRequest;
import backend.academy.scrapper.dto.LinkResponse;
import backend.academy.scrapper.dto.ListLinksResponse;
import backend.academy.scrapper.dto.RemoveLinkRequest;
import main.java.backend.academy.exception.InvalidLinkException;
import main.java.backend.academy.exception.NoResponceException;
import backend.academy.scrapper.model.ApiErrorResponse;
import backend.academy.scrapper.model.Link;
import backend.academy.scrapper.service.LinkService;
import backend.academy.scrapper.utils.LinkChecker;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

@Slf4j
@RestController
@RequestMapping("/scrapper/api/v1")
@RequiredArgsConstructor
public class ScrapperController {
    private final LinkService linkService;
    private final LinkChecker linkChecker;

    @PostMapping("/tg-chat/{id}")
    public ResponseEntity<?> registerChat(@PathVariable long id) {
        log.atDebug().setMessage("Зарегистрирован чат.")
            .addKeyValue("chatID", id).log();

        try {
            linkService.addChat(id);
            return ResponseEntity.ok().build();
        } catch (Exception e) {
            ApiErrorResponse errorResponse = new ApiErrorResponse(
                "Некорректные параметры запроса",
                "400",
                e.getClass().getSimpleName(),
                e.getMessage(),
                Arrays.stream(e.getStackTrace()).map(StackTraceElement::toString).toList()
            );
            return ResponseEntity.badRequest().body(errorResponse);
        }
    }

    @DeleteMapping("/tg-chat/{id}")
    public ResponseEntity<?> deleteChat(@PathVariable long id) {
        log.atDebug().setMessage("Удалён чат.")
            .addKeyValue("chatID", id).log();

        try {
            linkService.removeChat(id);
            return ResponseEntity.ok().build();
        } catch (Exception e) {
            ApiErrorResponse errorResponse = new ApiErrorResponse(
                "Некорректные параметры запроса",
                "400",
                e.getClass().getSimpleName(),
                e.getMessage(),
                Arrays.stream(e.getStackTrace()).map(StackTraceElement::toString).toList()
            );
            return ResponseEntity.badRequest().body(errorResponse);
        }
    }

    @GetMapping(value = "/links", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<?> getLinks(@RequestHeader("Tg-Chat-Id") long chatId) {
        log.atDebug().setMessage("Запрос всех ссылок чата:")
            .addKeyValue("chatID", chatId).log();

        try {
            List<Link> links = linkService.getLinks(chatId);
            List<LinkResponse> linkResponses = links.stream()
                .map(link -> new LinkResponse(link.id(), link.url(), link.tags(), link.filters()))
                .toList();
            ListLinksResponse response = new ListLinksResponse(linkResponses, linkResponses.size());
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            ApiErrorResponse errorResponse = new ApiErrorResponse(
                "Некорректные параметры запроса",
                "400",
                e.getClass().getSimpleName(),
                e.getMessage(),
                Arrays.stream(e.getStackTrace()).map(StackTraceElement::toString).toList()
            );
            return ResponseEntity.badRequest().body(errorResponse);
        }
    }

    @PostMapping(value = "/links", consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<?> addLink(@RequestHeader("Tg-Chat-Id") long chatId,
                                     @Valid @RequestBody AddLinkRequest request) {
        log.atDebug().setMessage("Запрос на добавление ссылки:")
            .addKeyValue("chatID", chatId)
            .addKeyValue("url", request)
            .log();

        String url = request.link();

        try {
            String initialLastUpdated = linkChecker.checkAndGetLastUpdated(url);

            Link link = new Link(System.currentTimeMillis(), url, request.tags(), request.filters(), initialLastUpdated);
            boolean added = linkService.addLink(chatId, link);

            if (!added) {
                log.atError().setMessage("Ссылка уже добавлена:")
                    .addKeyValue("chatID", chatId).addKeyValue("url", url).log();
                ApiErrorResponse errorResponse = new ApiErrorResponse(
                    "Ссылка уже добавлена: " + url,
                    "400",
                    "LinkAlreadyExistsException",
                    "Ссылка уже добавлена в систему",
                    new ArrayList<>()
                );
                return ResponseEntity.status(HttpStatus.CONFLICT).body(errorResponse);
            }

            return ResponseEntity.ok(new LinkResponse(link.id(), link.url(), link.tags(), link.filters()));
        } catch (InvalidLinkException e) {
            ApiErrorResponse errorResponse = new ApiErrorResponse(
                "Некорректная или неподдерживаемая ссылка: " + url,
                "400",
                "InvalidLinkException",
                e.getMessage(),
                Arrays.stream(e.getStackTrace()).map(StackTraceElement::toString).toList()
            );
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(errorResponse);
        } // В контракте не указано, но я добавил...
        catch (NoResponceException e) {
            ApiErrorResponse errorResponse = new ApiErrorResponse(
                "Ошибка: сервер недоступен: " + url,
                "500",
                "NoResponceException",
                e.getMessage(),
                Arrays.stream(e.getStackTrace()).map(StackTraceElement::toString).toList()
            );
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorResponse);
        }
    }

    @DeleteMapping(value = "/links", consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<?> removeLink(
        @RequestHeader("Tg-Chat-Id") long chatId,
        @Valid @RequestBody RemoveLinkRequest request) {
        log.atDebug().setMessage("Запрос на удаление ссылки:")
            .addKeyValue("chatID", chatId)
            .addKeyValue("url", request.link())
            .log();

        Link removedLink = linkService.removeLink(chatId, request.link());
        if (removedLink != null) {
            return ResponseEntity.ok(new LinkResponse(removedLink.id(), removedLink.url(), removedLink.tags(), removedLink.filters()));
        } else {
            ApiErrorResponse errorResponse = new ApiErrorResponse(
                "Ссылка не найдена",
                "404",
                "LinkNotFoundException",
                "Ссылка не найдена в базе данных",
                new ArrayList<>()
            );
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(errorResponse);
        }
    }
}
