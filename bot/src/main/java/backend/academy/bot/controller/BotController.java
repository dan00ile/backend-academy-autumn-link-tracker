package backend.academy.bot.controller;

import backend.academy.bot.service.BotService;
import lombok.RequiredArgsConstructor;
import main.java.backend.academy.dto.LinkUpdate;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/updates")
@RequiredArgsConstructor
public class BotController {
    private final BotService botService;

    @PostMapping(consumes = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<?> receiveUpdate(@RequestBody LinkUpdate update) {
        if (update == null || update.url() == null || update.tgChatIds() == null) {
            return ResponseEntity.badRequest().build();
        }
        for (long chatId : update.tgChatIds()) {
            botService.sendMessage(chatId, "Обновление по ссылке: " + update.url());
        }
        return ResponseEntity.ok().build();
    }
}
