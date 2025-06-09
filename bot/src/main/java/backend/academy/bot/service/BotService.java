package backend.academy.bot.service;

import backend.academy.bot.dto.DialogData;
import backend.academy.bot.handler.BotUpdateListener;
import backend.academy.bot.repository.DialogRepository;
import backend.academy.bot.utils.BotCommands;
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
        try {
            log.info("Инициализация Telegram бота...");
            bot.setUpdatesListener(new BotUpdateListener(this));
            setMyCommands();
            log.info("Telegram бот успешно инициализирован");
        } catch (Exception e) {
            log.error("Ошибка при инициализации Telegram бота", e);
            throw new RuntimeException("Не удалось инициализировать Telegram бота. Проверьте TELEGRAM_TOKEN", e);
        }
    }

    private void setMyCommands() {
        BotCommand[] commands = {
            new BotCommand("/start", BotCommands.START.description()),
            new BotCommand("/help", BotCommands.HELP.description()),
            new BotCommand("/track", BotCommands.TRACK.description()),
            new BotCommand("/untrack", BotCommands.UNTRACK.description()),
            new BotCommand("/list", BotCommands.LIST.description()),
            new BotCommand("/createtag", BotCommands.CREATE_TAG.description()),
            new BotCommand("/listtags", BotCommands.LIST_TAGS.description()),
            new BotCommand("/addtag", BotCommands.ADD_TAG.description()),
            new BotCommand("/removetag", BotCommands.REMOVE_TAG.description()),
            new BotCommand("/tagsforlink", BotCommands.TAGS_FOR_LINK.description()),
            new BotCommand("/addfilter", BotCommands.ADD_FILTER.description()),
            new BotCommand("/removefilter", BotCommands.REMOVE_FILTER.description()),
            new BotCommand("/listfilters", BotCommands.LIST_FILTERS.description()),
            new BotCommand("/notificationmode", BotCommands.NOTIFICATION_MODE.description()),
            new BotCommand("/batchtime", BotCommands.BATCH_TIME.description()),
            new BotCommand("/settings", BotCommands.NOTIFICATION_SETTINGS.description())
        };

        SetMyCommands setMyCommands = new SetMyCommands(commands);
        bot.execute(setMyCommands);
    }

    public void handleUpdate(Update update) {
        if (update.message() == null || update.message().text() == null) return;

        long chatId = update.message().chat().id();
        String message = update.message().text().trim();

        DialogData dialog = dialogRepository.findByChatId(chatId).orElse(new DialogData());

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
