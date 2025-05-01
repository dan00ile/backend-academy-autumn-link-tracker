package backend.academy.bot.service;

import backend.academy.bot.dto.DialogData;
import backend.academy.bot.handler.BotUpdateListener;
import backend.academy.bot.repository.DialogRepository;
import backend.academy.bot.utils.DialogState;
import com.pengrad.telegrambot.TelegramBot;
import com.pengrad.telegrambot.model.BotCommand;
import com.pengrad.telegrambot.model.Update;
import com.pengrad.telegrambot.request.SetMyCommands;
import jakarta.annotation.PostConstruct;
import java.util.List;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@Slf4j
public class BotService {
    private final TelegramBot bot;
    private final DialogRepository dialogRepository;
    private final CommandHandler commandHandler;
    private final DialogHandler dialogHandler;
    private final MessageSender messageSender;

    @PostConstruct
    public void init() {
        bot.setUpdatesListener(new BotUpdateListener(this));
        setMyCommands();
    }

    private void setMyCommands() {
        BotCommand[] commands = {
            new BotCommand("/start", "Начать работу в боте"),
            new BotCommand("/help", "Показать список команд"),
            new BotCommand("/track", "Добавить ссылку для отслеживания"),
            new BotCommand("/untrack", "Удалить ссылку из отслеживания"),
            new BotCommand("/list", "Показать список отслеживаемых ссылок"),
            new BotCommand("/createtag", "Создать новый тег"),
            new BotCommand("/listtags", "Показать список тегов"),
            new BotCommand("/addtag", "Добавить тег к ссылке"),
            new BotCommand("/removetag", "Удалить тег у ссылки"),
            new BotCommand("/tagsforlink", "Показать теги для ссылки")
        };

        SetMyCommands setMyCommands = new SetMyCommands(commands);
        bot.execute(setMyCommands);
    }

    public void handleUpdate(Update update) {
        if (update.message() == null || update.message().text() == null) return;

        long chatId = update.message().chat().id();
        String message = update.message().text().trim();

        DialogData dialog = null;
        try {
            dialog = dialogRepository.findByChatId(chatId).orElse(new DialogData());
        } catch (Exception e) {
            log.error("Ошибка при получении диалога: {}", e.getMessage());
            dialog = new DialogData();
        }

        if (dialog.state() != null && dialog.state() != DialogState.NONE) {
            dialogHandler.handleDialog(chatId, message, dialog);
        } else {
            commandHandler.handleCommand(chatId, message);
        }
    }

    public void sendMessages(List<Long> chatIds, String text) {
        messageSender.sendMessages(chatIds, text);
    }

    public void sendMessage(long chatId, String text) {
        messageSender.sendMessage(chatId, text);
    }
}
