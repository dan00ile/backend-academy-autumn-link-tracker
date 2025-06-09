package backend.academy.scrapper.service.impl;

import backend.academy.scrapper.config.ScrapperConfig;
import backend.academy.scrapper.dto.LinkUpdate;
import backend.academy.scrapper.service.NotificationService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.support.SendResult;
import org.springframework.stereotype.Service;

@Slf4j
@Service
@RequiredArgsConstructor
@ConditionalOnProperty(name = "app.message-transport", havingValue = "Kafka")
public class KafkaNotificationService implements NotificationService {

    private final KafkaTemplate<String, LinkUpdate> kafkaTemplate;
    private final ScrapperConfig scrapperConfig;

    @Override
    public void sendNotification(LinkUpdate update) {
        try {
            String topicName = scrapperConfig.kafka().topic().linkUpdates();
            log.info("Отправка Kafka уведомления в топик {}: {}", topicName, update);
            
            kafkaTemplate.send(topicName, update.url(), update)
                    .whenComplete((result, throwable) -> {
                        if (throwable == null) {
                            SendResult<String, LinkUpdate> sendResult = result;
                            log.info("Kafka уведомление успешно отправлено: topic={}, partition={}, offset={}",
                                    sendResult.getRecordMetadata().topic(),
                                    sendResult.getRecordMetadata().partition(),
                                    sendResult.getRecordMetadata().offset());
                        } else {
                            log.error("Ошибка при отправке Kafka уведомления: {}", throwable.getMessage(), throwable);
                        }
                    });
        } catch (Exception e) {
            log.error("Ошибка при отправке Kafka уведомления: {}", e.getMessage(), e);
            throw new RuntimeException("Не удалось отправить Kafka уведомление", e);
        }
    }
} 