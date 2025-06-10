package backend.academy.scrapper.config;

import backend.academy.scrapper.service.NotificationService;
import backend.academy.scrapper.service.impl.HttpNotificationService;
import backend.academy.scrapper.service.impl.KafkaNotificationService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Slf4j
@Configuration
public class NotificationConfig {

    @Bean
    @Qualifier("delegateNotificationService")
    public NotificationService delegateNotificationService(
            @Autowired(required = false) @Qualifier("httpNotificationService")
                    HttpNotificationService httpNotificationService,
            @Autowired(required = false) @Qualifier("kafkaNotificationService")
                    KafkaNotificationService kafkaNotificationService) {

        if (kafkaNotificationService != null) {
            log.info("Настроен делегат Kafka для уведомлений");
            return kafkaNotificationService;
        } else if (httpNotificationService != null) {
            log.info("Настроен делегат HTTP для уведомлений");
            return httpNotificationService;
        } else {
            throw new IllegalStateException("Не найден ни один сервис уведомлений для делегата!");
        }
    }
}
