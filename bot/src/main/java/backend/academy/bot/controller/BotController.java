package backend.academy.bot.controller;

import backend.academy.bot.service.BotService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import java.util.Arrays;
import java.util.List;

@Controller
@RequiredArgsConstructor
public class BotController {
    private final BotService botService;

    @PostMapping(value = "/updates/{url}/{chatIds}", produces = MediaType.TEXT_PLAIN_VALUE)
    public ResponseEntity<String> receiveUpdate(@PathVariable String url, @PathVariable String chatIds) {
        List<Long> chatIdList = Arrays.stream(chatIds.split(","))
            .map(Long::parseLong)
            .toList();
        for (long chatId : chatIdList) {
            botService.sendMessage(chatId, "Обновление по ссылке: " + url);
        }
        return ResponseEntity.ok("Update processed");
    }
}
