package backend.academy.bot.handler;

import backend.academy.bot.service.BotService;
import com.pengrad.telegrambot.UpdatesListener;
import com.pengrad.telegrambot.model.Update;
import lombok.extern.slf4j.Slf4j;
import java.util.List;

@Slf4j
public class BotUpdateListener implements UpdatesListener {
    private final BotService botService;

    public BotUpdateListener(BotService botService) {
        this.botService = botService;
    }

    @Override
    public int process(List<Update> updates) {
        log.info("Received {} updates", updates.size());
        for (Update update : updates) {
            botService.handleUpdate(update);
        }
        return UpdatesListener.CONFIRMED_UPDATES_ALL;
    }
}
