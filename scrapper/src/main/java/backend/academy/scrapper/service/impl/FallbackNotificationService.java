package backend.academy.scrapper.service.impl;

import backend.academy.scrapper.config.ScrapperConfig;
import backend.academy.scrapper.dto.LinkUpdate;
import backend.academy.scrapper.service.NotificationService;
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import io.github.resilience4j.retry.annotation.Retry;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;

@Slf4j
@Service("fallbackNotificationService")
@RequiredArgsConstructor
@ConditionalOnProperty(name = "app.notification.fallback.enabled", havingValue = "true")
public class FallbackNotificationService implements NotificationService {

    private final WebClient botWebClient;
    private final KafkaTemplate<String, LinkUpdate> kafkaTemplate;
    private final ScrapperConfig scrapperConfig;

    @Override
    @Retry(name = "botClient", fallbackMethod = "sendViaKafkaFallback")
    @CircuitBreaker(name = "botClient", fallbackMethod = "sendViaKafkaFallback")
    public void sendNotification(LinkUpdate update) {
        log.info("Попытка отправки уведомления через HTTP: {}", update);

        try {
            botWebClient
                    .post()
                    .uri("/updates")
                    .bodyValue(update)
                    .retrieve()
                    .bodyToMono(Void.class)
                    .timeout(java.time.Duration.ofSeconds(10))
                    .block();

            log.info("HTTP уведомление успешно отправлено");
        } catch (Exception e) {
            log.warn("Ошибка при отправке HTTP уведомления, переключение на Kafka fallback: {}", e.getMessage());
            throw e;
        }
    }

    public void sendViaKafkaFallback(LinkUpdate update, Exception ex) {
        log.info("Fallback: отправка уведомления через Kafka после неудачи HTTP: {}", ex.getMessage());
        sendViaKafka(update);
    }

    private void sendViaKafka(LinkUpdate update) {
        try {
            String topicName = scrapperConfig.kafka().topic().linkUpdates();
            log.info("Отправка Kafka уведомления в топик {}: {}", topicName, update);

            kafkaTemplate.send(topicName, update.url(), update).whenComplete((result, throwable) -> {
                if (throwable == null) {
                    log.info(
                            "Kafka fallback уведомление успешно отправлено: topic={}, partition={}, offset={}",
                            result.getRecordMetadata().topic(),
                            result.getRecordMetadata().partition(),
                            result.getRecordMetadata().offset());
                } else {
                    log.error(
                            "Критическая ошибка: не удалось отправить уведомление ни через HTTP, ни через Kafka",
                            throwable);
                }
            });
        } catch (Exception e) {
            log.error("Критическая ошибка при отправке Kafka fallback уведомления", e);
            throw new RuntimeException("Все методы отправки уведомлений недоступны", e);
        }
    }
}
