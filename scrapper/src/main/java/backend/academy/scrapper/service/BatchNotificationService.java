package backend.academy.scrapper.service;

import backend.academy.scrapper.dto.LinkUpdate;
import java.util.List;

public interface BatchNotificationService {
    void addToBatch(LinkUpdate update);

    void sendBatchForChat(Long chatId);

    void sendScheduledBatches();

    List<LinkUpdate> getBatchedNotifications(Long chatId);

    void clearBatchForChat(Long chatId);
}
