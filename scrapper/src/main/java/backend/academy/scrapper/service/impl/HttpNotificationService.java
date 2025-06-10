package backend.academy.scrapper.service.impl;

import backend.academy.scrapper.config.ScrapperConfig;
import backend.academy.scrapper.dto.LinkUpdate;
import backend.academy.scrapper.service.NotificationService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

@Slf4j
@Service("httpNotificationService")
@RequiredArgsConstructor
@ConditionalOnProperty(name = "app.message-transport", havingValue = "HTTP")
public class HttpNotificationService implements NotificationService {

    private final RestTemplate restTemplate;
    private final ScrapperConfig scrapperConfig;

    @Override
    public void sendNotification(LinkUpdate update) {
        try {
            String botUrl = scrapperConfig.bot().baseUrl() + "/updates";
            log.info("Отправка HTTP уведомления на {}: {}", botUrl, update);
            restTemplate.postForEntity(botUrl, update, Void.class);
            log.info("HTTP уведомление успешно отправлено");
        } catch (Exception e) {
            log.error("Ошибка при отправке HTTP уведомления: {}", e.getMessage(), e);
            throw new RuntimeException("Не удалось отправить HTTP уведомление", e);
        }
    }
} 