package backend.academy.scrapper.client;

import com.github.tomakehurst.wiremock.WireMockServer;
import com.github.tomakehurst.wiremock.client.WireMock;
import com.github.tomakehurst.wiremock.core.WireMockConfiguration;
import com.github.tomakehurst.wiremock.stubbing.Scenario;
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
    "app.github.base-url=http://localhost:8089",
    "app.github.token=test-token",
    "resilience4j.retry.instances.gitHubClient.max-attempts=3",
    "resilience4j.retry.instances.gitHubClient.wait-duration=100ms"
})
public class RetryTest {

    private WireMockServer wireMockServer;

    @Autowired
    private GitHubClient gitHubClient;

    @BeforeEach
    void setUp() {
        wireMockServer = new WireMockServer(WireMockConfiguration.options().port(8089));
        wireMockServer.start();
        WireMock.configureFor("localhost", 8089);
    }

    @AfterEach
    void tearDown() {
        wireMockServer.stop();
    }

    @Test
    void testRetryOn500Error() {
        stubFor(get(urlPathMatching("/repos/.*/issues.*"))
                .inScenario("Retry Scenario")
                .whenScenarioStateIs(Scenario.STARTED)
                .willReturn(aResponse()
                        .withStatus(500)
                        .withBody("Internal Server Error"))
                .willSetStateTo("First Retry"));

        stubFor(get(urlPathMatching("/repos/.*/issues.*"))
                .inScenario("Retry Scenario")
                .whenScenarioStateIs("First Retry")
                .willReturn(aResponse()
                        .withStatus(500)
                        .withBody("Internal Server Error"))
                .willSetStateTo("Second Retry"));

        stubFor(get(urlPathMatching("/repos/.*/issues.*"))
                .inScenario("Retry Scenario")
                .whenScenarioStateIs("Second Retry")
                .willReturn(aResponse()
                        .withStatus(200)
                        .withHeader("Content-Type", "application/json")
                        .withBody("[]")));

        LocalDateTime result = gitHubClient.getLastUpdated("https://github.com/test/repo");

        verify(exactly(3), getRequestedFor(urlPathMatching("/repos/.*/issues.*")));
        assertNotNull(result);
    }

    @Test
    void testNoRetryOn404Error() {
        stubFor(get(urlPathMatching("/repos/.*/issues.*"))
                .willReturn(aResponse()
                        .withStatus(404)
                        .withBody("Not Found")));

        assertThrows(WebClientResponseException.class, () -> {
            gitHubClient.getLastUpdated("https://github.com/test/repo");
        });

        verify(exactly(1), getRequestedFor(urlPathMatching("/repos/.*/issues.*")));
    }

    @Test
    void testRetryOnSpecificErrorCodes() {
        int[] retryableCodes = {500, 502, 503, 504};

        for (int code : retryableCodes) {
            String scenarioName = "Retry Scenario " + code;

            stubFor(get(urlPathMatching("/test-" + code))
                    .inScenario(scenarioName)
                    .whenScenarioStateIs(Scenario.STARTED)
                    .willReturn(aResponse()
                            .withStatus(code)
                            .withBody("Error"))
                    .willSetStateTo("Success"));

            stubFor(get(urlPathMatching("/test-" + code))
                    .inScenario(scenarioName)
                    .whenScenarioStateIs("Success")
                    .willReturn(aResponse()
                            .withStatus(200)
                            .withHeader("Content-Type", "application/json")
                            .withBody("[]")));
        }
    }
}
