package backend.academy.scrapper.client;

import com.github.tomakehurst.wiremock.WireMockServer;
import com.github.tomakehurst.wiremock.client.WireMock;
import com.github.tomakehurst.wiremock.core.WireMockConfiguration;
import io.github.resilience4j.circuitbreaker.CallNotPermittedException;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.TestPropertySource;
import org.springframework.web.reactive.function.client.WebClientResponseException;

import java.time.LocalDateTime;

import static com.github.tomakehurst.wiremock.client.WireMock.*;
import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@TestPropertySource(properties = {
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

    @BeforeEach
    void setUp() {
        wireMockServer = new WireMockServer(WireMockConfiguration.options().port(8088));
        wireMockServer.start();
        WireMock.configureFor("localhost", 8088);
    }

    @AfterEach
    void tearDown() {
        wireMockServer.stop();
    }

    @Test
    void testCircuitBreakerOpensAfterFailures() {
        stubFor(get(urlPathMatching("/repos/.*/issues.*"))
                .willReturn(aResponse()
                        .withStatus(500)
                        .withFixedDelay(3000)
                        .withBody("Internal Server Error")));

        for (int i = 0; i < 3; i++) {
            assertThrows(WebClientResponseException.class, () -> {
                gitHubClient.getLastUpdated("https://github.com/test/repo");
            });
        }

        long startTime = System.currentTimeMillis();

        assertThrows(CallNotPermittedException.class, () -> {
            gitHubClient.getLastUpdated("https://github.com/test/repo");
        });

        long endTime = System.currentTimeMillis();
        long executionTime = endTime - startTime;

        assertTrue(executionTime < 1000,
            "Circuit breaker должен вернуть ошибку немедленно, но выполнение заняло: " + executionTime + "мс");

        verify(moreThan(3), getRequestedFor(urlPathMatching("/repos/.*/issues.*")));
    }

    @Test
    void testCircuitBreakerTransitionsToHalfOpen() throws InterruptedException {
        stubFor(get(urlPathMatching("/repos/.*/issues.*"))
                .willReturn(aResponse()
                        .withStatus(500)
                        .withBody("Internal Server Error")));

        for (int i = 0; i < 3; i++) {
            assertThrows(WebClientResponseException.class, () -> {
                gitHubClient.getLastUpdated("https://github.com/test/repo");
            });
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
                .willReturn(aResponse()
                        .withStatus(500)
                        .withFixedDelay(5000)
                        .withBody("Internal Server Error")));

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

        assertTrue(executionTime < 2000,
            "Circuit breaker должен fail fast, но выполнение заняло: " + executionTime + "мс");
    }
}
