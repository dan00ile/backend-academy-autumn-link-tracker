package backend.academy.scrapper.controller;

import backend.academy.scrapper.dto.AddLinkRequest;
import backend.academy.scrapper.dto.LinkDTO;
import backend.academy.scrapper.dto.LinkResponse;
import backend.academy.scrapper.dto.ListLinksResponse;
import backend.academy.scrapper.dto.RemoveLinkRequest;
import backend.academy.scrapper.exception.ChatNotFoundException;
import backend.academy.scrapper.service.ChatLinkService;
import backend.academy.scrapper.service.ChatService;
import backend.academy.scrapper.sheduler.LinkChecker;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.time.LocalDateTime;

@Slf4j
@RestController
@RequestMapping("/scrapper/api/v1")
@RequiredArgsConstructor
public class ScrapperController {
    private final ChatService chatService;
    private final ChatLinkService chatLinkService;
    private final LinkChecker linkChecker;

    @PostMapping("/tg-chat/{id}")
    public ResponseEntity<?> registerChat(@PathVariable long id) {
        log.atDebug()
                .setMessage("Зарегистрирован чат.")
                .addKeyValue("chatID", id)
                .log();

        chatService.addChat(id);
        return ResponseEntity.ok().build();
    }

    @DeleteMapping("/tg-chat/{id}")
    public ResponseEntity<?> deleteChat(@PathVariable long id) {
        log.atDebug().setMessage("Удалён чат.").addKeyValue("chatID", id).log();

        chatService.removeChat(id);
        return ResponseEntity.ok().build();
    }

    @GetMapping(value = "/links", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<?> getLinks(@RequestHeader("Tg-Chat-Id") long chatId) {
        log.atDebug()
                .setMessage("Запрос всех ссылок чата:")
                .addKeyValue("chatID", chatId)
                .log();

        if (!chatService.chatExists(chatId)) {
            throw new ChatNotFoundException("Чат не найден");
        }

        ListLinksResponse response = chatLinkService.getListLinksResponse(chatId);
        return ResponseEntity.ok(response);
    }

    @PostMapping(
            value = "/links",
            consumes = MediaType.APPLICATION_JSON_VALUE,
            produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<?> addLink(
            @RequestHeader("Tg-Chat-Id") long chatId, @Valid @RequestBody AddLinkRequest request) {
        log.atDebug()
                .setMessage("Запрос на добавление ссылки:")
                .addKeyValue("chatID", chatId)
                .addKeyValue("url", request)
                .log();

        if (!chatService.chatExists(chatId)) {
            throw new ChatNotFoundException("Чат не найден");
        }

        String url = request.link();
        LocalDateTime initialLastUpdated = linkChecker.checkAndGetLastUpdated(url);
        LinkDTO link = new LinkDTO(url, request.tags(), request.filters(), initialLastUpdated);

        LinkResponse response = chatLinkService.addLink(chatId, link);
        return ResponseEntity.ok(response);
    }

    @DeleteMapping(
            value = "/links",
            consumes = MediaType.APPLICATION_JSON_VALUE,
            produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<?> removeLink(
            @RequestHeader("Tg-Chat-Id") long chatId, @Valid @RequestBody RemoveLinkRequest request) {
        log.atDebug()
                .setMessage("Запрос на удаление ссылки:")
                .addKeyValue("chatID", chatId)
                .addKeyValue("url", request.link())
                .log();

        if (!chatService.chatExists(chatId)) {
            throw new ChatNotFoundException("Чат не найден");
        }

        LinkResponse response = chatLinkService.removeLink(chatId, request.link());
        return ResponseEntity.ok(response);
    }
}
