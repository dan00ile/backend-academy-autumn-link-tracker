package backend.academy.scrapper.service;

import backend.academy.scrapper.dto.LinkUpdate;
import backend.academy.scrapper.service.impl.FallbackNotificationService;
import com.github.tomakehurst.wiremock.WireMockServer;
import com.github.tomakehurst.wiremock.client.WireMock;
import com.github.tomakehurst.wiremock.core.WireMockConfiguration;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.context.TestPropertySource;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.kafka.ConfluentKafkaContainer;

import java.util.List;

import static com.github.tomakehurst.wiremock.client.WireMock.*;
import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@Testcontainers
@TestPropertySource(properties = {
    "spring.datasource.url=jdbc:tc:postgresql:17-alpine:///test_db?TC_TMPFS=/testtmpfs:rw",
    "spring.jpa.hibernate.ddl-auto=create-drop",
    "spring.liquibase.enabled=false",
    "app.notification.fallback.enabled=true",
    "app.bot.base-url=http://localhost:8087",
    "resilience4j.retry.instances.botClient.max-attempts=2",
    "resilience4j.retry.instances.botClient.wait-duration=100ms",
    "resilience4j.circuitbreaker.instances.botClient.sliding-window-size=2",
    "resilience4j.circuitbreaker.instances.botClient.minimum-number-of-calls=2",
    "resilience4j.circuitbreaker.instances.botClient.failure-rate-threshold=100"
})
public class FallbackNotificationTest {

    @Container
    static ConfluentKafkaContainer kafkaContainer = new ConfluentKafkaContainer("confluentinc/cp-kafka:7.4.0");

    @DynamicPropertySource
    static void configureProperties(DynamicPropertyRegistry registry) {
        registry.add("app.kafka.bootstrap-servers", kafkaContainer::getBootstrapServers);
    }

    private WireMockServer wireMockServer;

    @Autowired
    private FallbackNotificationService fallbackNotificationService;

    @BeforeEach
    void setUp() {
        wireMockServer = new WireMockServer(WireMockConfiguration.options().port(8087));
        wireMockServer.start();
        WireMock.configureFor("localhost", 8087);
    }

    @AfterEach
    void tearDown() {
        wireMockServer.stop();
    }

    @Test
    void testSuccessfulHttpNotification() {
        stubFor(post(urlEqualTo("/updates"))
                .willReturn(aResponse()
                        .withStatus(200)
                        .withBody("OK")));

        LinkUpdate update = new LinkUpdate(
                1L,
                "https://github.com/test/repo",
                "Test update",
                "testuser",
                List.of(12345L)
        );

        assertDoesNotThrow(() -> {
            fallbackNotificationService.sendNotification(update);
        });

        verify(exactly(1), postRequestedFor(urlEqualTo("/updates")));
    }

    @Test
    void testHttpFailureFallbackToKafka() throws Exception {
        stubFor(post(urlEqualTo("/updates"))
                .willReturn(aResponse()
                        .withStatus(500)
                        .withBody("Internal Server Error")));

        LinkUpdate update = new LinkUpdate(
                1L,
                "https://github.com/test/repo",
                "Test update",
                "testuser",
                List.of(12345L)
        );

        assertDoesNotThrow(() -> {
            fallbackNotificationService.sendNotification(update);
        });

        verify(moreThan(0), postRequestedFor(urlEqualTo("/updates")));
    }

    @Test
    void testHttpTimeoutFallbackToKafka() throws Exception {
        stubFor(post(urlEqualTo("/updates"))
                .willReturn(aResponse()
                        .withStatus(200)
                        .withFixedDelay(15000)
                        .withBody("OK")));

        LinkUpdate update = new LinkUpdate(
                1L,
                "https://github.com/test/repo",
                "Test update",
                "testuser",
                List.of(12345L)
        );

        assertDoesNotThrow(() -> {
            fallbackNotificationService.sendNotification(update);
        });

        verify(moreThan(0), postRequestedFor(urlEqualTo("/updates")));
    }
}
