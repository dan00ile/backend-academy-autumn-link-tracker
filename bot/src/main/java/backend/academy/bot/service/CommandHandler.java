package backend.academy.bot.service;

import backend.academy.bot.client.ScrapperClient;
import backend.academy.bot.dto.LinkResponse;
import backend.academy.bot.dto.LinksResponse;
import backend.academy.bot.repository.InMemoryDialogRepository;
import backend.academy.bot.utils.DialogData;
import backend.academy.bot.utils.DialogState;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import java.util.List;

@Component
@RequiredArgsConstructor
public class CommandHandler {
    private final ScrapperClient scrapperClient;
    private final InMemoryDialogRepository dialogRepository;
    private final BotService botService;

    public void handleCommand(long chatId, String message) {
        switch (message) {
            case "/start":
                scrapperClient.registerChat(chatId);
                botService.sendMessage(chatId, "Добро пожаловать!");
                break;
            case "/help":
                botService.sendMessage(chatId, "Команды: /start, /help, /track, /untrack, /list");
                break;
            case "/track":
                DialogData dialogData = new DialogData();
                dialogData.state(DialogState.WAITING_FOR_TRACK_LINK);
                dialogRepository.addDialog(chatId, dialogData);
                botService.sendMessage(chatId, "Введите ссылку для отслеживания");
                break;
            case "/untrack":
                DialogData untrackDialogData = new DialogData();
                untrackDialogData.state(DialogState.WAITING_FOR_UNTRACK_LINK);
                dialogRepository.addDialog(chatId, untrackDialogData);
                botService.sendMessage(chatId, "Введите ссылку для удаления");
                break;
            case "/list":
                LinksResponse linksResponse = scrapperClient.getLinks(chatId);
                List<LinkResponse> links = linksResponse.links();
                if (links.isEmpty()) {
                    botService.sendMessage(chatId, "Список пуст");
                } else {
                    StringBuilder response = new StringBuilder("Ваши ссылки:\n");
                    for (LinkResponse link : links) {
                        response.append(link.url()).append("\n");
                        response.append("Теги: ").append(String.join(", ", link.tags())).append("\n");
                        response.append("Фильтры: ").append(String.join(", ", link.filters())).append("\n\n");
                    }
                    botService.sendMessage(chatId, response.toString());
                }
                break;
            default:
                botService.sendMessage(chatId, "Неизвестная команда. Введите /help для списка команд.");
        }
    }
}
