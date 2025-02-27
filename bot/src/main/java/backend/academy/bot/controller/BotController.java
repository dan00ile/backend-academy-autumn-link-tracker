package backend.academy.bot.controller;

import backend.academy.bot.entity.LinkUpdate;
import com.pengrad.telegrambot.TelegramBot;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

@Controller
@RequiredArgsConstructor
public class BotController {
    private final TelegramBot bot;

    @PostMapping("/updates")
    public ResponseEntity<Void> receiveUpdate(@RequestBody LinkUpdate update) {
        for (long chatId : update.tgChatIds()) {
            bot.sendMessage(chatId, "Обновление по ссылке: " + update.url());
        }
        return ResponseEntity.ok().build();
    }
}
