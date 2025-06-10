package backend.academy.scrapper.client;

import static com.github.tomakehurst.wiremock.client.WireMock.*;
import static org.junit.jupiter.api.Assertions.*;

import backend.academy.scrapper.exception.NoResponceException;
import com.github.tomakehurst.wiremock.WireMockServer;
import com.github.tomakehurst.wiremock.client.WireMock;
import com.github.tomakehurst.wiremock.core.WireMockConfiguration;
import io.github.resilience4j.circuitbreaker.CallNotPermittedException;
import io.github.resilience4j.circuitbreaker.CircuitBreaker;
import io.github.resilience4j.circuitbreaker.CircuitBreakerRegistry;
import java.time.LocalDateTime;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.TestPropertySource;
import org.testcontainers.junit.jupiter.Testcontainers;

@SpringBootTest
@Testcontainers
@TestPropertySource(
        properties = {
            "spring.datasource.url=jdbc:tc:postgresql:17-alpine:///test_db?TC_TMPFS=/testtmpfs:rw",
            "spring.datasource.driver-class-name=org.testcontainers.jdbc.ContainerDatabaseDriver",
            "spring.jpa.hibernate.ddl-auto=create-drop",
            "spring.liquibase.enabled=false",
            "app.github.base-url=http://localhost:8088",
            "app.github.token=test-token",
            "resilience4j.circuitbreaker.instances.gitHubClient.sliding-window-size=3",
            "resilience4j.circuitbreaker.instances.gitHubClient.minimum-number-of-calls=3",
            "resilience4j.circuitbreaker.instances.gitHubClient.failure-rate-threshold=100",
            "resilience4j.circuitbreaker.instances.gitHubClient.wait-duration-in-open-state=2s",
            "resilience4j.circuitbreaker.instances.gitHubClient.permitted-number-of-calls-in-half-open-state=1",
            "resilience4j.retry.instances.gitHubClient.max-attempts=1"
        })
public class CircuitBreakerTest {

    private WireMockServer wireMockServer;

    @Autowired
    private GitHubClient gitHubClient;

    @Autowired
    private CircuitBreakerRegistry circuitBreakerRegistry;

    @BeforeEach
    void setUp() {
        wireMockServer = new WireMockServer(WireMockConfiguration.options().port(8088));
        wireMockServer.start();
        WireMock.configureFor("localhost", 8088);

        CircuitBreaker circuitBreaker = circuitBreakerRegistry.circuitBreaker("gitHubClient");
        circuitBreaker.reset();
    }

    @AfterEach
    void tearDown() {
        wireMockServer.stop();
    }

    @Test
    void testCircuitBreakerOpensAfterFailures() {
        stubFor(get(urlPathMatching("/repos/.*/issues.*"))
                .willReturn(aResponse().withStatus(500).withBody("Internal Server Error")));

        for (int i = 0; i < 3; i++) {
            try {
                gitHubClient.getLastUpdated("https://github.com/test/repo");
                fail("Ожидалось исключение на попытке " + (i + 1));
            } catch (NoResponceException e) {
                assertTrue(e.getMessage().contains("Сервер GitHub недоступен"));
            } catch (CallNotPermittedException e) {
                fail("Circuit Breaker не должен быть открыт на попытке " + (i + 1));
            }
        }

        long startTime = System.currentTimeMillis();

        assertThrows(CallNotPermittedException.class, () -> {
            gitHubClient.getLastUpdated("https://github.com/test/repo");
        });

        long endTime = System.currentTimeMillis();
        long executionTime = endTime - startTime;

        assertTrue(
                executionTime < 1000,
                "Circuit breaker должен вернуть ошибку немедленно, но выполнение заняло: " + executionTime + "мс");
    }

    @Test
    void testCircuitBreakerTransitionsToHalfOpen() throws InterruptedException {
        stubFor(get(urlPathMatching("/repos/.*/issues.*"))
                .willReturn(aResponse().withStatus(500).withBody("Internal Server Error")));

        for (int i = 0; i < 3; i++) {
            try {
                gitHubClient.getLastUpdated("https://github.com/test/repo");
                fail("Ожидалось исключение на попытке " + (i + 1));
            } catch (NoResponceException e) {
            } catch (CallNotPermittedException e) {
                fail("Circuit Breaker не должен быть открыт на попытке " + (i + 1));
            }
        }

        assertThrows(CallNotPermittedException.class, () -> {
            gitHubClient.getLastUpdated("https://github.com/test/repo");
        });

        Thread.sleep(3000);

        stubFor(get(urlPathMatching("/repos/.*/issues.*"))
                .willReturn(aResponse()
                        .withStatus(200)
                        .withHeader("Content-Type", "application/json")
                        .withBody("[]")));

        LocalDateTime result = gitHubClient.getLastUpdated("https://github.com/test/repo");
        assertNotNull(result);
    }

    @Test
    void testCircuitBreakerFailsFast() {
        stubFor(get(urlPathMatching("/repos/.*/issues.*"))
                .willReturn(aResponse().withStatus(500).withBody("Internal Server Error")));

        for (int i = 0; i < 3; i++) {
            try {
                gitHubClient.getLastUpdated("https://github.com/test/repo");
            } catch (Exception e) {
            }
        }

        long startTime = System.currentTimeMillis();

        assertThrows(CallNotPermittedException.class, () -> {
            gitHubClient.getLastUpdated("https://github.com/test/repo");
        });

        long endTime = System.currentTimeMillis();
        long executionTime = endTime - startTime;

        assertTrue(
                executionTime < 1000,
                "Circuit breaker должен fail fast, но выполнение заняло: " + executionTime + "мс");
    }
}
