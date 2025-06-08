package backend.academy.bot.service;

import com.pengrad.telegrambot.TelegramBot;
import com.pengrad.telegrambot.request.SendMessage;
import java.util.List;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Slf4j
@Service
@RequiredArgsConstructor
public class MessageSender {
    private final TelegramBot bot;

    public void sendMessage(long chatId, String text) {
        SendMessage request = new SendMessage(chatId, text);
        log.atInfo()
                .setMessage("Отправка сообщения")
                .addKeyValue("chatId", chatId)
                .addKeyValue("text", text)
                .log();
        bot.execute(request);
    }

    public void sendMessages(List<Long> chatIds, String text) {
        for (long chatId : chatIds) {
            sendMessage(chatId, text);
        }
    }
}
