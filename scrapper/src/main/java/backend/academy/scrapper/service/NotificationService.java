package backend.academy.scrapper.service;

import backend.academy.scrapper.dto.LinkUpdate;

public interface NotificationService {
    void sendNotification(LinkUpdate update);
}
