package backend.academy.bot.utils;

import backend.academy.bot.service.BotService;
import com.pengrad.telegrambot.UpdatesListener;
import com.pengrad.telegrambot.model.Update;
import java.util.List;

public class BotUpdateListener implements UpdatesListener {
    private final BotService botService;

    public BotUpdateListener(BotService botService) {
        this.botService = botService;
    }

    @Override
    public int process(List<Update> updates) {
        for (Update update : updates) {
            botService.handleUpdate(update);
        }
        return UpdatesListener.CONFIRMED_UPDATES_ALL;
    }
}
