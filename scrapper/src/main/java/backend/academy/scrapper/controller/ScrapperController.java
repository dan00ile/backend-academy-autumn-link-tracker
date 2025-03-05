package backend.academy.scrapper.controller;

import backend.academy.scrapper.dto.AddLinkRequest;
import backend.academy.scrapper.dto.LinkResponse;
import backend.academy.scrapper.dto.ListLinksResponse;
import backend.academy.scrapper.dto.RemoveLinkRequest;
import backend.academy.scrapper.model.Link;
import backend.academy.scrapper.service.LinkService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/scrapper/api/v1")
@RequiredArgsConstructor
public class ScrapperController {
    private final LinkService linkService;

    @PostMapping("/tg-chat/{id}")
    public ResponseEntity<Void> registerChat(@PathVariable long id) {
        linkService.addChat(id);
        return ResponseEntity.ok().build();
    }

    @DeleteMapping("/tg-chat/{id}")
    public ResponseEntity<Void> deleteChat(@PathVariable long id) {
        linkService.removeChat(id);
        return ResponseEntity.ok().build();
    }

    @GetMapping(value = "/links", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<ListLinksResponse> getLinks(@RequestHeader("Tg-Chat-Id") long chatId) {
        List<Link> links = linkService.getLinks(chatId);
        List<LinkResponse> linkResponses = links.stream()
            .map(link -> new LinkResponse(link.id(), link.url(), link.tags(), link.filters()))
            .toList();
        return ResponseEntity.ok(new ListLinksResponse(linkResponses, linkResponses.size()));
    }

    @PostMapping(value = "/links", consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<LinkResponse> addLink(
        @RequestHeader("Tg-Chat-Id") long chatId,
        @Valid @RequestBody AddLinkRequest request) {
        if (request == null) {
            return ResponseEntity.badRequest().build();
        }
        Link link = new Link(System.currentTimeMillis(), request.link(), request.tags(), request.filters(), "");
        linkService.addLink(chatId, link);
        return ResponseEntity.ok(new LinkResponse(link.id(), link.url(), link.tags(), link.filters()));
    }

    @DeleteMapping(value = "/links", consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<LinkResponse> removeLink(
        @RequestHeader("Tg-Chat-Id") long chatId,
        @Valid @RequestBody RemoveLinkRequest request) {
        if (request == null) {
            return ResponseEntity.badRequest().build();
        }
        Link removedLink = linkService.removeLink(chatId, request.link());
        if (removedLink != null) {
            return ResponseEntity.ok(new LinkResponse(removedLink.id(), removedLink.url(), removedLink.tags(), removedLink.filters()));
        } else {
            return ResponseEntity.notFound().build();
        }
    }
}
