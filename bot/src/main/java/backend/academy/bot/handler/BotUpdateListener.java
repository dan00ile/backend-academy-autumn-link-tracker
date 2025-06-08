package backend.academy.bot.handler;

import backend.academy.bot.service.BotService;
import com.pengrad.telegrambot.UpdatesListener;
import com.pengrad.telegrambot.model.Update;
import java.util.List;
import lombok.extern.slf4j.Slf4j;

@Slf4j
public class BotUpdateListener implements UpdatesListener {
    private final BotService botService;

    public BotUpdateListener(BotService botService) {
        this.botService = botService;
    }

    @Override
    public int process(List<Update> updates) {
        try {
            log.info("Received {} updates", updates.size());
            for (Update update : updates) {
                try {
                    botService.handleUpdate(update);
                } catch (Exception e) {
                    log.error("Ошибка при обработке update: {}", e.getMessage(), e);
                }
            }
            return CONFIRMED_UPDATES_ALL;
        } catch (Exception e) {
            log.error("Критическая ошибка в BotUpdateListener: {}", e.getMessage(), e);
            // Возвращаем CONFIRMED_UPDATES_ALL, чтобы предотвратить бесконечный цикл переподключений
            return CONFIRMED_UPDATES_ALL;
        }
    }
}
