package backend.academy.scrapper.service;

import static org.awaitility.Awaitility.await;
import static org.junit.jupiter.api.Assertions.assertEquals;

import backend.academy.scrapper.dto.LinkUpdate;
import backend.academy.scrapper.service.impl.KafkaNotificationService;
import java.time.Duration;
import java.util.List;
import java.util.concurrent.TimeUnit;
import org.apache.kafka.clients.consumer.ConsumerConfig;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.apache.kafka.clients.consumer.KafkaConsumer;
import org.apache.kafka.common.serialization.StringDeserializer;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.kafka.support.serializer.JsonDeserializer;
import org.springframework.kafka.test.utils.KafkaTestUtils;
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
class KafkaNotificationServiceTest {

    @Container
    static KafkaContainer kafka = new KafkaContainer(DockerImageName.parse("apache/kafka-native:latest"))
            .withEmbeddedZookeeper();

    @DynamicPropertySource
    static void configureProperties(DynamicPropertyRegistry registry) {
        registry.add("app.kafka.bootstrap-servers", kafka::getBootstrapServers);
    }

    @Autowired
    private KafkaNotificationService kafkaNotificationService;

    @Test
    void shouldSendNotificationToKafka() {
        String topicName = "link-updates";
        LinkUpdate linkUpdate = new LinkUpdate(1L, "https://github.com/test/repo", "Test update", List.of(123L));

        var consumerProps = KafkaTestUtils.consumerProps(kafka.getBootstrapServers(), "test-group", "true");
        consumerProps.put(ConsumerConfig.KEY_DESERIALIZER_CLASS_CONFIG, StringDeserializer.class);
        consumerProps.put(ConsumerConfig.VALUE_DESERIALIZER_CLASS_CONFIG, JsonDeserializer.class);
        consumerProps.put(JsonDeserializer.VALUE_DEFAULT_TYPE, LinkUpdate.class.getName());
        consumerProps.put(JsonDeserializer.TRUSTED_PACKAGES, "*");

        KafkaConsumer<String, LinkUpdate> consumer = new KafkaConsumer<>(consumerProps);
        consumer.subscribe(List.of(topicName));

        kafkaNotificationService.sendNotification(linkUpdate);

        await().atMost(10, TimeUnit.SECONDS)
                .untilAsserted(() -> {
                    var records = consumer.poll(Duration.ofMillis(1000));
                    assertEquals(1, records.count());

                    ConsumerRecord<String, LinkUpdate> record = records.iterator().next();
                    assertEquals(linkUpdate.url(), record.key());
                    assertEquals(linkUpdate.id(), record.value().id());
                    assertEquals(linkUpdate.url(), record.value().url());
                    assertEquals(linkUpdate.description(), record.value().description());
                    assertEquals(linkUpdate.tgChatIds(), record.value().tgChatIds());
                });

        consumer.close();
    }
}
