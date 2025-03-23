package backend.academy.bot.service;

import java.util.List;

public interface MessageSender {
    void sendMessage(long chatId, String text);
    void sendMessages(List<Long> chatIds, String text);
}
