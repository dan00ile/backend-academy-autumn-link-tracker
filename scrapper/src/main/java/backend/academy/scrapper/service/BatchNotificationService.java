package backend.academy.scrapper.service;

import backend.academy.scrapper.dto.LinkUpdate;

public interface BatchNotificationService {
    void addToBatch(LinkUpdate update);
    void sendBatchForChat(Long chatId);
    void sendScheduledBatches();
}
