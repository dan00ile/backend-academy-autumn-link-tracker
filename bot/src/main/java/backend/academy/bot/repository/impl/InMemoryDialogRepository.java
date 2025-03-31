package backend.academy.bot.repository.impl;

import backend.academy.bot.dto.DialogData;
import backend.academy.bot.repository.DialogRepository;
import org.springframework.stereotype.Repository;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

@Repository
public class InMemoryDialogRepository implements DialogRepository {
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
