package backend.academy.bot.repository;

import backend.academy.bot.utils.DialogData;
import org.springframework.stereotype.Repository;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

@Repository
public class InMemoryDialogRepository {
    private final Map<Long, DialogData> dialogs = new ConcurrentHashMap<>();

    public void addDialog(Long chatId, DialogData dialogData) {
        dialogs.put(chatId, dialogData);
    }

    public void updateDialog(Long chatId, DialogData dialogData) {
        dialogs.put(chatId, dialogData);
    }
    public Optional<DialogData> findByChatId(Long chatId) {
        return Optional.ofNullable(dialogs.get(chatId));
    }

    public void removeDialog(Long chatId) {
        dialogs.remove(chatId);
    }
}
