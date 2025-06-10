package backend.academy.bot.service;

import backend.academy.bot.dto.LinkUpdate;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.support.Acknowledgment;
import org.springframework.kafka.support.KafkaHeaders;
import org.springframework.messaging.handler.annotation.Header;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.stereotype.Service;

@Slf4j
@Service
@RequiredArgsConstructor
@ConditionalOnProperty(name = "app.message-transport", havingValue = "Kafka")
public class KafkaLinkUpdateListener {

    private final BotService botService;

    @KafkaListener(topics = "${app.kafka.topic.link-updates:link-updates}")
    public void handleLinkUpdate(
            @Payload LinkUpdate update,
            @Header(KafkaHeaders.RECEIVED_TOPIC) String topic,
            @Header(KafkaHeaders.RECEIVED_PARTITION) int partition,
            @Header(KafkaHeaders.OFFSET) long offset,
            Acknowledgment acknowledgment) {

        try {
            log.info(
                    "Получено Kafka уведомление: topic={}, partition={}, offset={}, update={}",
                    topic,
                    partition,
                    offset,
                    update);

            if (update == null) {
                log.warn("Получено null уведомление, пропускаем обработку");
                acknowledgment.acknowledge();
                return;
            }

            if (update.tgChatIds() == null || update.tgChatIds().isEmpty()) {
                log.warn("Получено уведомление с пустым списком chatIds: {}", update);
                acknowledgment.acknowledge();
                return;
            }

            String message = "Обновление по ссылке: " + update.url() + "\n\n" + update.description();
            if (update.authorUsername() != null && !update.authorUsername().isEmpty()) {
                message += "\n\nАвтор: " + update.authorUsername();
            }
            botService.sendMessages(update.tgChatIds(), message);

            acknowledgment.acknowledge();
            log.info("Kafka уведомление успешно обработано");

        } catch (Exception e) {
            log.error("Ошибка при обработке Kafka уведомления", e);
            throw e;
        }
    }
}
