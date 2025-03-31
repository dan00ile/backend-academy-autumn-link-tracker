package backend.academy.bot.repository.impl;

import backend.academy.bot.dto.DialogData;
import backend.academy.bot.repository.DialogRepository;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import org.springframework.stereotype.Repository;

@Repository
public class InMemoryDialogRepository implements DialogRepository {
    private final Map<Long, DialogData> dialogs = new ConcurrentHashMap<>();

    @Override
    public void addDialog(Long chatId, DialogData dialogData) {
        dialogs.put(chatId, dialogData);
    }

    @Override
    public void updateDialog(Long chatId, DialogData dialogData) {
        dialogs.put(chatId, dialogData);
    }

    @Override
    public Optional<DialogData> findByChatId(Long chatId) {
        return Optional.ofNullable(dialogs.get(chatId));
    }

    @Override
    public void removeDialog(Long chatId) {
        dialogs.remove(chatId);
    }
}
