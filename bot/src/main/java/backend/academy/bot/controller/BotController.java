package backend.academy.bot.controller;

import backend.academy.bot.dto.LinkUpdate;
import backend.academy.bot.service.BotService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Slf4j
@RestController
@RequestMapping("/updates")
@RequiredArgsConstructor
public class BotController {
    private final BotService botService;

    @PostMapping(consumes = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<?> receiveUpdate(@Valid @RequestBody LinkUpdate update) {
        log.atInfo().setMessage("Received update").addKeyValue("update", update).log();
        if (update == null) {
            return ResponseEntity.badRequest().build();
        }

        String message = "Обновление по ссылке: " + update.url() + "\n\n" + update.description();
        if (update.authorUsername() != null && !update.authorUsername().isEmpty()) {
            message += "\n\nАвтор: " + update.authorUsername();
        }
        botService.sendMessages(update.tgChatIds(), message);

        return ResponseEntity.ok().build();
    }
}
