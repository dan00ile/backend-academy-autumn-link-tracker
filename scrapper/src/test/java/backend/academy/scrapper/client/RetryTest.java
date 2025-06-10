package backend.academy.scrapper.client;

import static com.github.tomakehurst.wiremock.client.WireMock.*;
import static org.junit.jupiter.api.Assertions.*;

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
import org.testcontainers.junit.jupiter.Testcontainers;

@SpringBootTest
@Testcontainers
@TestPropertySource(
        properties = {
            "spring.datasource.url=jdbc:tc:postgresql:17-alpine:///test_db?TC_TMPFS=/testtmpfs:rw",
            "spring.datasource.driver-class-name=org.testcontainers.jdbc.ContainerDatabaseDriver",
            "spring.jpa.hibernate.ddl-auto=create-drop",
            "spring.liquibase.enabled=false",
            "app.github.base-url=http://localhost:8089",
            "app.github.token=test-token",
            "resilience4j.retry.instances.gitHubClient.max-attempts=3",
            "resilience4j.retry.instances.gitHubClient.wait-duration=100ms",
            "resilience4j.retry.instances.gitHubClient.retry-exceptions[0]=org.springframework.web.reactive.function.client.WebClientResponseException.InternalServerError",
            "resilience4j.retry.instances.gitHubClient.retry-exceptions[1]=org.springframework.web.reactive.function.client.WebClientResponseException.BadGateway",
            "resilience4j.retry.instances.gitHubClient.retry-exceptions[2]=org.springframework.web.reactive.function.client.WebClientResponseException.ServiceUnavailable",
            "resilience4j.retry.instances.gitHubClient.retry-exceptions[3]=org.springframework.web.reactive.function.client.WebClientResponseException.GatewayTimeout",
            "resilience4j.retry.instances.gitHubClient.retry-exceptions[4]=backend.academy.scrapper.exception.NoResponceException"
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
    void testRetryOnSpecificErrorCodes() {
        int[] retryableCodes = {500, 502, 503, 504};

        for (int code : retryableCodes) {
            String scenarioName = "Retry Scenario " + code;

            stubFor(get(urlPathMatching("/test-" + code))
                    .inScenario(scenarioName)
                    .whenScenarioStateIs(Scenario.STARTED)
                    .willReturn(aResponse().withStatus(code).withBody("Error"))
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

    @Test
    void testRetryFailsAfterMaxAttempts() {
        stubFor(get(urlPathMatching("/repos/.*/issues.*"))
                .willReturn(aResponse().withStatus(500).withBody("Internal Server Error")));

        assertThrows(backend.academy.scrapper.exception.NoResponceException.class, () -> {
            gitHubClient.getLastUpdated("https://github.com/test/repo");
        });

        verify(exactly(3), getRequestedFor(urlPathMatching("/repos/.*/issues.*")));
    }
}
