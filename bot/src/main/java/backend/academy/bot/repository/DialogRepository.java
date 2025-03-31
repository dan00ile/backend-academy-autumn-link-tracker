package backend.academy.bot.repository;

import backend.academy.bot.dto.DialogData;
import java.util.Optional;

public interface DialogRepository {
    void addDialog(Long chatId, DialogData dialogData);

    void updateDialog(Long chatId, DialogData dialogData);

    Optional<DialogData> findByChatId(Long chatId);

    void removeDialog(Long chatId);
}
