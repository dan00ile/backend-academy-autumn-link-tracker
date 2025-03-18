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

    @Autowired
    public BotService(BotConfig botConfig, ScrapperClient scrapperClient, InMemoryDialogRepository dialogRepository) {
        this.scrapperClient = scrapperClient;
        this.dialogRepository = dialogRepository;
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
            handleDialog(chatId, message, dialog);
        } else {
            handleCommand(chatId, message);
        }
    }

    private void handleCommand(long chatId, String message) {
        switch (message) {
            case "/start":
                scrapperClient.registerChat(chatId);
                sendMessage(chatId, "Добро пожаловать!");
                break;
            case "/help":
                sendMessage(chatId, "Команды: /start, /help, /track, /untrack, /list");
                break;
            case "/track":
                DialogData dialogData = new DialogData();
                dialogData.state(DialogState.WAITING_FOR_TRACK_LINK);
                dialogRepository.addDialog(chatId, dialogData);
                sendMessage(chatId, "Введите ссылку для отслеживания");
                break;
            case "/untrack":
                DialogData untrackDialogData = new DialogData();
                untrackDialogData.state(DialogState.WAITING_FOR_UNTRACK_LINK);
                dialogRepository.addDialog(chatId, untrackDialogData);
                sendMessage(chatId, "Введите ссылку для удаления");
                break;
            case "/list":
                LinksResponse linksResponse = scrapperClient.getLinks(chatId);
                List<LinkResponse> links = linksResponse.links();
                if (links.isEmpty()) {
                    sendMessage(chatId, "Список пуст");
                } else {
                    StringBuilder response = new StringBuilder("Ваши ссылки:\n");
                    for (LinkResponse link : links) {
                        response.append(link.url()).append("\n");
                        response.append("Теги: ").append(String.join(", ", link.tags())).append("\n");
                        response.append("Фильтры: ").append(String.join(", ", link.filters())).append("\n\n");
                    }
                    sendMessage(chatId, response.toString());
                }
                break;
            default:
                sendMessage(chatId, "Неизвестная команда. Введите /help для списка команд.");
        }
    }

    private void handleDialog(long chatId, String message, DialogData dialog) {
        if (dialog.state() == null) {
            sendMessage(chatId, "Ошибка: состояние диалога не установлено.");
            dialogRepository.removeDialog(chatId);
            return;
        }

        switch (dialog.state()) {
            case WAITING_FOR_TRACK_LINK:
                if (message.isEmpty()) {
                    sendMessage(chatId, "Ссылка не может быть пустой. Попробуйте снова.");
                    return;
                }
                dialog.link(message);
                dialog.state(DialogState.WAITING_FOR_TAGS);
                sendMessage(chatId, "Введите теги (опционально, через пробел) или пропустите (/skip)");
                break;
            case WAITING_FOR_TAGS:
                if (!message.equals("/skip")) dialog.tags(Arrays.asList(message.split("\\s+")));
                dialog.state(DialogState.WAITING_FOR_FILTERS);
                sendMessage(chatId, "Настройте фильтры (опционально, через пробел) или пропустите (/skip)");
                break;
            case WAITING_FOR_FILTERS:
                if (!message.equals("/skip")) dialog.filters(Arrays.asList(message.split("\\s+")));
                try {
                    scrapperClient.addLink(chatId, dialog.link(), dialog.tags(), dialog.filters());
                    sendMessage(chatId, "Ссылка успешно добавлена!");
                } catch (Exception e) {
                    sendMessage(chatId, "Ошибка: " + e.getMessage());
                }
                dialogRepository.removeDialog(chatId);
                break;
            case WAITING_FOR_UNTRACK_LINK:
                try {
                    scrapperClient.removeLink(chatId, message);
                    sendMessage(chatId, "Ссылка удалена!");
                } catch (Exception e) {
                    sendMessage(chatId, "Ошибка при удалении ссылки: " + e.getMessage());
                }
                break;
            default:
                sendMessage(chatId, "Неизвестное состояние диалога.");
                dialogRepository.removeDialog(chatId);
                break;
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
