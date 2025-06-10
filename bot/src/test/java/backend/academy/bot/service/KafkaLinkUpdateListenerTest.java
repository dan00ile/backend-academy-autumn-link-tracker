package backend.academy.bot.service;

import static org.awaitility.Awaitility.await;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.verify;

import backend.academy.bot.dto.LinkUpdate;
import java.time.Duration;
import java.util.List;
import java.util.concurrent.TimeUnit;
import org.apache.kafka.clients.producer.KafkaProducer;
import org.apache.kafka.clients.producer.ProducerConfig;
import org.apache.kafka.clients.producer.ProducerRecord;
import org.apache.kafka.common.serialization.StringSerializer;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Primary;
import org.springframework.kafka.support.serializer.JsonSerializer;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.context.TestPropertySource;
import org.testcontainers.containers.KafkaContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.utility.DockerImageName;

@SpringBootTest
@Testcontainers
@DirtiesContext
@TestPropertySource(properties = {
        "app.message-transport=Kafka"
})
class KafkaLinkUpdateListenerTest {

    @Container
    static KafkaContainer kafka = new KafkaContainer(DockerImageName.parse("apache/kafka-native:latest")
            .asCompatibleSubstituteFor("confluentinc/cp-kafka"));

    @DynamicPropertySource
    static void configureProperties(DynamicPropertyRegistry registry) {
        registry.add("app.kafka.bootstrap-servers", kafka::getBootstrapServers);
    }

    @TestConfiguration
    static class TestConfig {
        @Bean
        @Primary
        public BotService testBotService() {
            return org.mockito.Mockito.mock(BotService.class);
        }
    }

    @Autowired
    private BotService botService;

    @Test
    void shouldProcessValidMessage() {
        String topicName = "link-updates";
        LinkUpdate linkUpdate = new LinkUpdate(1L, "https://github.com/test/repo", "Test update", "testuser", List.of(123L));

        var producerProps = kafka.getBootstrapServers();
        var producer = new KafkaProducer<String, LinkUpdate>(
                java.util.Map.of(
                        ProducerConfig.BOOTSTRAP_SERVERS_CONFIG, producerProps,
                        ProducerConfig.KEY_SERIALIZER_CLASS_CONFIG, StringSerializer.class,
                        ProducerConfig.VALUE_SERIALIZER_CLASS_CONFIG, JsonSerializer.class
                )
        );

        producer.send(new ProducerRecord<>(topicName, linkUpdate.url(), linkUpdate));
        producer.close();

        await().atMost(10, TimeUnit.SECONDS)
                .untilAsserted(() -> {
                    verify(botService).sendMessages(
                            List.of(123L),
                            "Обновление по ссылке: https://github.com/test/repo\n\nTest update"
                    );
                });
    }

    @Test
    void shouldHandleInvalidMessage() {
        String topicName = "link-updates";
        String invalidJson = "invalid json";

        var producerProps = kafka.getBootstrapServers();
        var producer = new KafkaProducer<String, String>(
                java.util.Map.of(
                        ProducerConfig.BOOTSTRAP_SERVERS_CONFIG, producerProps,
                        ProducerConfig.KEY_SERIALIZER_CLASS_CONFIG, StringSerializer.class,
                        ProducerConfig.VALUE_SERIALIZER_CLASS_CONFIG, StringSerializer.class
                )
        );

        producer.send(new ProducerRecord<>(topicName, "test-key", invalidJson));
        producer.close();

        await().atMost(5, TimeUnit.SECONDS)
                .pollDelay(Duration.ofSeconds(2))
                .untilAsserted(() -> {
                    verify(botService, org.mockito.Mockito.never()).sendMessages(anyList(), anyString());
                });
    }
}
