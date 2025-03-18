package backend.academy.bot.service;

import backend.academy.bot.BotConfig;
import backend.academy.bot.client.ScrapperClient;
import backend.academy.bot.dto.LinkResponse;
import backend.academy.bot.dto.LinksResponse;
import backend.academy.bot.repository.InMemoryDialogRepository;
import backend.academy.bot.utils.BotUpdateListener;
import backend.academy.bot.utils.DialogData;
import backend.academy.bot.utils.DialogState;
import com.pengrad.telegrambot.TelegramBot;
import com.pengrad.telegrambot.model.BotCommand;
import com.pengrad.telegrambot.model.Update;
import com.pengrad.telegrambot.request.SendMessage;
import com.pengrad.telegrambot.request.SetMyCommands;
import jakarta.annotation.PostConstruct;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.Arrays;
import java.util.List;

@Service
public class BotService {
    private final TelegramBot bot;
    private final ScrapperClient scrapperClient;
    private final InMemoryDialogRepository dialogRepository;
    private final CommandHandler commandHandler;
    private final DialogHandler dialogHandler;

    @Autowired
    public BotService(BotConfig botConfig, ScrapperClient scrapperClient, InMemoryDialogRepository dialogRepository,
        CommandHandler commandHandler, DialogHandler dialogHandler) {
        this.scrapperClient = scrapperClient;
        this.dialogRepository = dialogRepository;
        this.commandHandler = commandHandler;
        this.dialogHandler = dialogHandler;
        this.bot = new TelegramBot(botConfig.telegramToken());
    }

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
            new BotCommand("/list", "Показать список отслеживаемых ссылок")
        };

        SetMyCommands setMyCommands = new SetMyCommands(commands);
        bot.execute(setMyCommands);
    }

    public void handleUpdate(Update update) {
        if (update.message() == null || update.message().text() == null) return;

        long chatId = update.message().chat().id();
        String message = update.message().text().trim();

        DialogData dialog = dialogRepository.findByChatId(chatId)
            .orElse(new DialogData());

        if (dialog.state() != null && dialog.state() != DialogState.NONE) {
            dialogHandler.handleDialog(chatId, message, dialog);
        } else {
            commandHandler.handleCommand(chatId, message);
        }
    }

    public void sendMessage(long chatId, String text) {
        SendMessage request = new SendMessage(chatId, text);
        bot.execute(request);
    }

    public void sendMessages(List<Long> chatIds, String text) {
        for (long chatId : chatIds) {
            sendMessage(chatId, text);
        }
    }
}
