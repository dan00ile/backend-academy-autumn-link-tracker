package backend.academy.scrapper.controller;

import backend.academy.scrapper.dto.CreateTagRequest;
import backend.academy.scrapper.dto.TagResponse;
import backend.academy.scrapper.dto.ListTagsResponse;
import backend.academy.scrapper.service.TagService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Slf4j
@RestController
@RequestMapping("/scrapper/api/v1/tags")
@RequiredArgsConstructor
public class TagController {
    private final TagService tagService;

    @PostMapping(
            consumes = MediaType.APPLICATION_JSON_VALUE,
            produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<TagResponse> createTag(@Valid @RequestBody CreateTagRequest request) {
        log.debug("Создание нового тега: {}", request.name());
        return ResponseEntity.status(HttpStatus.CREATED).body(tagService.createTag(request));
    }

    @GetMapping(produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<ListTagsResponse> getAllTags() {
        log.debug("Получение списка всех тегов");
        return ResponseEntity.ok(tagService.getAllTags());
    }

    @GetMapping(value = "/{id}", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<TagResponse> getTagById(@PathVariable Long id) {
        log.debug("Получение тега по ID: {}", id);
        return ResponseEntity.ok(tagService.getTagById(id));
    }

    @GetMapping(value = "/byName", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<TagResponse> getTagByName(@RequestParam String name) {
        log.debug("Получение тега по имени: {}", name);
        return ResponseEntity.ok(tagService.getTagByName(name));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteTag(@PathVariable Long id) {
        log.debug("Удаление тега с ID: {}", id);
        tagService.deleteTag(id);
        return ResponseEntity.noContent().build();
    }

    @PostMapping(
            value = "/chat",
            consumes = MediaType.APPLICATION_JSON_VALUE,
            produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<TagResponse> createTagForChat(
            @RequestHeader("Tg-Chat-Id") Long chatId,
            @Valid @RequestBody CreateTagRequest request) {
        log.debug("Создание нового тега '{}' для чата {}", request.name(), chatId);
        return ResponseEntity.status(HttpStatus.CREATED).body(tagService.createTagForChat(chatId, request));
    }

    @GetMapping(value = "/chat", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<List<TagResponse>> getTagsByChat(@RequestHeader("Tg-Chat-Id") Long chatId) {
        log.debug("Получение списка тегов чата {}", chatId);
        return ResponseEntity.ok(tagService.getTagsByChat(chatId));
    }

    @PostMapping("/chat/tag/{tagId}")
    public ResponseEntity<?> addTagToChat(
            @RequestHeader("Tg-Chat-Id") Long chatId,
            @PathVariable Long tagId) {
        log.debug("Добавление тега {} к чату {}", tagId, chatId);
        tagService.addTagToChat(chatId, tagId);
        return ResponseEntity.ok().build();
    }

    @DeleteMapping("/chat/tag/{tagId}")
    public ResponseEntity<?> removeTagFromChat(
            @RequestHeader("Tg-Chat-Id") Long chatId,
            @PathVariable Long tagId) {
        log.debug("Удаление тега {} из чата {}", tagId, chatId);
        tagService.removeTagFromChat(chatId, tagId);
        return ResponseEntity.noContent().build();
    }

    @GetMapping(value = "/link/{linkId}", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<List<TagResponse>> getTagsByLinkId(
            @PathVariable Long linkId,
            @RequestHeader("Tg-Chat-Id") Long chatId) {
        log.debug("Получение тегов для ссылки {} в чате {}", linkId, chatId);
        return ResponseEntity.ok(tagService.getTagsByLinkId(linkId, chatId));
    }

    @GetMapping(value = "/link/{linkId}/available", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<List<TagResponse>> getAvailableTagsForLink(
            @PathVariable Long linkId,
            @RequestHeader("Tg-Chat-Id") Long chatId) {
        log.debug("Получение доступных тегов для ссылки {} в чате {}", linkId, chatId);
        return ResponseEntity.ok(tagService.getAvailableTagsForLink(chatId, linkId));
    }

    @PostMapping("/link/{linkId}/tag/{tagId}")
    public ResponseEntity<?> addTagToLink(
            @PathVariable Long linkId,
            @PathVariable Long tagId,
            @RequestHeader("Tg-Chat-Id") Long chatId) {
        log.debug("Добавление тега {} к ссылке {} в чате {}", tagId, linkId, chatId);
        tagService.addTagToLink(chatId, linkId, tagId);
        return ResponseEntity.ok().build();
    }

    @DeleteMapping("/link/{linkId}/tag/{tagId}")
    public ResponseEntity<?> removeTagFromLink(
            @PathVariable Long linkId,
            @PathVariable Long tagId,
            @RequestHeader("Tg-Chat-Id") Long chatId) {
        log.debug("Удаление тега {} из ссылки {} в чате {}", tagId, linkId, chatId);
        tagService.removeTagFromLink(chatId, linkId, tagId);
        return ResponseEntity.noContent().build();
    }
}
