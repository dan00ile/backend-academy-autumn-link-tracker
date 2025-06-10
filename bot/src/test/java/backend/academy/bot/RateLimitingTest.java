package backend.academy.bot;

import static org.junit.jupiter.api.Assertions.*;

import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicInteger;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.test.context.TestPropertySource;

@Disabled
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@TestPropertySource(
        properties = {
            "bucket4j.enabled=true",
            "bucket4j.filters[0].cache-name=testRateLimit",
            "bucket4j.filters[0].url=/.*",
            "bucket4j.filters[0].strategy=first",
            "bucket4j.filters[0].http-response-body={ \"error\": \"Too many requests\" }",
            "bucket4j.filters[0].rate-limits[0].cache-key=getRemoteAddr()",
            "bucket4j.filters[0].rate-limits[0].bandwidths[0].capacity=5",
            "bucket4j.filters[0].rate-limits[0].bandwidths[0].time=1",
            "bucket4j.filters[0].rate-limits[0].bandwidths[0].unit=minutes",
            "bucket4j.filters[0].rate-limits[0].bandwidths[0].refill-speed=interval"
        })
public class RateLimitingTest {

    @LocalServerPort
    private int port;

    @Autowired
    private TestRestTemplate restTemplate;

    @Test
    void testRateLimitingReturns429() throws InterruptedException {
        String url = "http://localhost:" + port + "/actuator/health";

        AtomicInteger successfulRequests = new AtomicInteger(0);
        AtomicInteger rateLimitedRequests = new AtomicInteger(0);

        ExecutorService executor = Executors.newFixedThreadPool(10);
        CountDownLatch latch = new CountDownLatch(6);

        for (int i = 0; i < 6; i++) {
            executor.submit(() -> {
                try {
                    ResponseEntity<String> response = restTemplate.getForEntity(url, String.class);

                    if (response.getStatusCode() == HttpStatus.OK) {
                        successfulRequests.incrementAndGet();
                    } else if (response.getStatusCode() == HttpStatus.TOO_MANY_REQUESTS) {
                        rateLimitedRequests.incrementAndGet();
                    }
                } catch (Exception e) {
                } finally {
                    latch.countDown();
                }
            });
        }

        latch.await();
        executor.shutdown();

        assertTrue(
                successfulRequests.get() <= 5,
                "Количество успешных запросов должно быть не больше 5, но было: " + successfulRequests.get());

        assertTrue(
                rateLimitedRequests.get() >= 1,
                "Должен быть хотя бы один запрос с кодом 429, но было: " + rateLimitedRequests.get());
    }

    @Test
    void testRateLimitingWithSequentialRequests() {
        String url = "http://localhost:" + port + "/actuator/health";

        for (int i = 0; i < 5; i++) {
            ResponseEntity<String> response = restTemplate.getForEntity(url, String.class);
            assertEquals(HttpStatus.OK, response.getStatusCode(), "Запрос " + (i + 1) + " должен быть успешным");
        }

        ResponseEntity<String> response = restTemplate.getForEntity(url, String.class);
        assertEquals(
                HttpStatus.TOO_MANY_REQUESTS,
                response.getStatusCode(),
                "6-й запрос должен вернуть 429 Too Many Requests");

        assertTrue(
                response.getBody().contains("Too many requests"),
                "Ответ должен содержать сообщение о превышении лимита");
    }
}
