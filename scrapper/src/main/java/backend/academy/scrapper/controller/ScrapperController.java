package backend.academy.scrapper.controller;

import backend.academy.scrapper.entity.Link;
import backend.academy.scrapper.service.LinkService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Arrays;
import java.util.Collections;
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

    @GetMapping(value = "/links", produces = MediaType.TEXT_PLAIN_VALUE)
    public ResponseEntity<String> getLinks(@RequestHeader(value = "Tg-Chat-Id") long chatId) {
        List<Link> links = linkService.getLinks(chatId);
        StringBuilder response = new StringBuilder();
        for (Link link : links) {
            response.append(link.url()).append("\n");
        }
        return ResponseEntity.ok(response.toString());
    }

    @PostMapping(value = "/links", consumes = MediaType.TEXT_PLAIN_VALUE, produces = MediaType.TEXT_PLAIN_VALUE)
    public ResponseEntity<String> addLink(
        @RequestHeader(value = "Tg-Chat-Id") long chatId,
        @RequestBody String linkData) {

        String[] parts = linkData.split(";", -1);
        if (parts.length != 3) {
            return ResponseEntity.badRequest().body("Invalid link data format");
        }

        String url = parts[0];
        List<String> tags = parts[1].isEmpty() ? Collections.emptyList() : Arrays.asList(parts[1].split(","));
        List<String> filters = parts[2].isEmpty() ? Collections.emptyList() : Arrays.asList(parts[2].split(","));

        Link link = new Link(System.currentTimeMillis(), url, tags, filters, "");
        linkService.addLink(chatId, link);
        return ResponseEntity.ok(link.url());
    }

    @DeleteMapping(value = "/links", consumes = MediaType.TEXT_PLAIN_VALUE, produces = MediaType.TEXT_PLAIN_VALUE)
    public ResponseEntity<String> removeLink(
        @RequestHeader(value = "Tg-Chat-Id") long chatId,
        @RequestBody String url) {
        linkService.removeLink(chatId, url);
        return ResponseEntity.ok("Link removed: " + url);
    }
}
