package backend.academy.bot.service;

import backend.academy.bot.client.ScrapperClient;
import backend.academy.bot.dto.DialogData;
import backend.academy.bot.dto.LinkResponse;
import backend.academy.bot.dto.LinksResponse;
import backend.academy.bot.repository.DialogRepository;
import backend.academy.bot.utils.BotCommand;
import backend.academy.bot.utils.DialogState;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class CommandHandler {
    private final MessageSender messageSender;
    private final ScrapperClient scrapperClient;
    private final DialogRepository dialogRepository;

    void handleCommand(long chatId, String message) {
        BotCommand command = BotCommand.fromString(message);
        if (command == null) {
            messageSender.sendMessage(chatId, "Неизвестная команда. Введите /help для списка команд.");
            return;
        }

        switch (command) {
            case START -> handleStart(chatId);
            case HELP -> handleHelp(chatId);
            case TRACK -> handleTrack(chatId);
            case UNTRACK -> handleUntrack(chatId);
            case LIST -> handleList(chatId);
        }
    }

    private void handleStart(long chatId) {
        scrapperClient.registerChat(chatId);
        messageSender.sendMessage(chatId, "Добро пожаловать!");
    }

    private void handleHelp(long chatId) {
        StringBuilder helpText = new StringBuilder("Доступные команды:\n");
        for (BotCommand cmd : BotCommand.values()) {
            helpText.append(cmd.command())
                    .append(" - ")
                    .append(cmd.description())
                    .append("\n");
        }
        messageSender.sendMessage(chatId, helpText.toString());
    }

    private void handleTrack(long chatId) {
        DialogData dialogData = new DialogData();
        dialogData.state(DialogState.WAITING_FOR_TRACK_LINK);
        dialogRepository.addDialog(chatId, dialogData);
        messageSender.sendMessage(chatId, "Введите ссылку для отслеживания");
    }

    private void handleUntrack(long chatId) {
        DialogData untrackDialogData = new DialogData();
        untrackDialogData.state(DialogState.WAITING_FOR_UNTRACK_LINK);
        dialogRepository.addDialog(chatId, untrackDialogData);
        messageSender.sendMessage(chatId, "Введите ссылку для удаления");
    }

    private void handleList(long chatId) {
        LinksResponse linksResponse = scrapperClient.getLinks(chatId);
        List<LinkResponse> links = linksResponse.links();
        if (links.isEmpty()) {
            messageSender.sendMessage(chatId, "Список пуст");
        } else {
            StringBuilder response = new StringBuilder("Ваши ссылки:\n");
            for (LinkResponse link : links) {
                response.append(link.url()).append("\n");
                response.append("Теги: ").append(String.join(", ", link.tags())).append("\n");
                response.append("Фильтры: ")
                        .append(String.join(", ", link.filters()))
                        .append("\n\n");
            }
            messageSender.sendMessage(chatId, response.toString());
        }
    }
}
