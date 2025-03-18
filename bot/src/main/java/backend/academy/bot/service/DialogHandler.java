package backend.academy.bot.service;

import backend.academy.bot.client.ScrapperClient;
import backend.academy.bot.repository.InMemoryDialogRepository;
import backend.academy.bot.utils.DialogData;
import backend.academy.bot.utils.DialogState;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import java.util.Arrays;

@Component
@RequiredArgsConstructor
public class DialogHandler {
    private final BotService botService;
    private final ScrapperClient scrapperClient;
    private final InMemoryDialogRepository dialogRepository;

    public void handleDialog(long chatId, String message, DialogData dialog) {
        if (dialog.state() == null) {
            botService.sendMessage(chatId, "Ошибка: состояние диалога не установлено.");
            dialogRepository.removeDialog(chatId);
            return;
        }

        switch (dialog.state()) {
            case WAITING_FOR_TRACK_LINK:
                if (message.isEmpty()) {
                    botService.sendMessage(chatId, "Ссылка не может быть пустой. Попробуйте снова.");
                    return;
                }
                dialog.link(message);
                dialog.state(DialogState.WAITING_FOR_TAGS);
                botService.sendMessage(chatId, "Введите теги (опционально, через пробел) или пропустите (/skip)");
                break;
            case WAITING_FOR_TAGS:
                if (!message.equals("/skip")) dialog.tags(Arrays.asList(message.split("\\s+")));
                dialog.state(DialogState.WAITING_FOR_FILTERS);
                botService.sendMessage(chatId, "Настройте фильтры (опционально, через пробел) " +
                    "или пропустите (/skip)");
                break;
            case WAITING_FOR_FILTERS:
                if (!message.equals("/skip")) dialog.filters(Arrays.asList(message.split("\\s+")));
                try {
                    scrapperClient.addLink(chatId, dialog.link(), dialog.tags(), dialog.filters());
                    botService.sendMessage(chatId, "Ссылка успешно добавлена!");
                } catch (Exception e) {
                    botService.sendMessage(chatId, "Ошибка: " + e.getMessage());
                }
                dialogRepository.removeDialog(chatId);
                break;
            case WAITING_FOR_UNTRACK_LINK:
                try {
                    scrapperClient.removeLink(chatId, message);
                    botService.sendMessage(chatId, "Ссылка удалена!");
                } catch (Exception e) {
                    botService.sendMessage(chatId, "Ошибка при удалении ссылки: " + e.getMessage());
                }
                break;
            default:
                botService.sendMessage(chatId, "Неизвестное состояние диалога.");
                dialogRepository.removeDialog(chatId);
                break;
        }
    }
}
