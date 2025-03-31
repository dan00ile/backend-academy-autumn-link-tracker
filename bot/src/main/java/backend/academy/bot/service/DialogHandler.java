package backend.academy.bot.service;

import backend.academy.bot.client.ScrapperClient;
import backend.academy.bot.repository.impl.InMemoryDialogRepository;
import backend.academy.bot.dto.DialogData;
import backend.academy.bot.utils.DialogState;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import java.util.Arrays;

@Component
@RequiredArgsConstructor
public class DialogHandler {
    private final MessageSender messageSender;
    private final ScrapperClient scrapperClient;
    private final InMemoryDialogRepository dialogRepository;

    void handleDialog(long chatId, String message, DialogData dialog) {
        if (dialog.state() == null) {
            messageSender.sendMessage(chatId, "Ошибка: состояние диалога не установлено.");
            dialogRepository.removeDialog(chatId);
            return;
        }

        switch (dialog.state()) {
            case WAITING_FOR_TRACK_LINK:
                if (message.isEmpty()) {
                    messageSender.sendMessage(chatId, "Ссылка не может быть пустой. Попробуйте снова.");
                    return;
                }
                dialog.link(message);
                dialog.state(DialogState.WAITING_FOR_TAGS);
                messageSender.sendMessage(chatId, "Введите теги (опционально, через пробел) или пропустите (/skip)");
                break;
            case WAITING_FOR_TAGS:
                if (!message.equals("/skip")) dialog.tags(Arrays.asList(message.split("\\s+")));
                dialog.state(DialogState.WAITING_FOR_FILTERS);
                messageSender.sendMessage(chatId, "Настройте фильтры (опционально, через пробел) " +
                    "или пропустите (/skip)");
                break;
            case WAITING_FOR_FILTERS:
                if (!message.equals("/skip")) dialog.filters(Arrays.asList(message.split("\\s+")));
                try {
                    scrapperClient.addLink(chatId, dialog.link(), dialog.tags(), dialog.filters());
                    messageSender.sendMessage(chatId, "Ссылка успешно добавлена!");
                } catch (Exception e) {
                    messageSender.sendMessage(chatId, "Ошибка: " + e.getMessage());
                }
                dialogRepository.removeDialog(chatId);
                break;
            case WAITING_FOR_UNTRACK_LINK:
                try {
                    scrapperClient.removeLink(chatId, message);
                    messageSender.sendMessage(chatId, "Ссылка удалена!");
                } catch (Exception e) {
                    messageSender.sendMessage(chatId, "Ошибка при удалении ссылки: " + e.getMessage());
                }
                break;
            default:
                messageSender.sendMessage(chatId, "Неизвестное состояние диалога.");
                dialogRepository.removeDialog(chatId);
                break;
        }
    }
}
