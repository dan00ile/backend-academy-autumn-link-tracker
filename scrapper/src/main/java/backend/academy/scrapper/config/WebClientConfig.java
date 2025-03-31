package backend.academy.scrapper.config;

import java.util.Map;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpHeaders;
import org.springframework.web.reactive.function.client.WebClient;

@Slf4j
@Configuration
public class WebClientConfig {
    @Bean
    public WebClient stackOverflowWebClient(ScrapperConfig scrapperConfig) {
        String accessToken = scrapperConfig.stackOverflow().accessToken();
        String key = scrapperConfig.stackOverflow().key();

        log.atDebug()
                .setMessage("StackOverflowClient initialized with baseUrl and token provided")
                .log();

        return WebClient.builder()
                .baseUrl(scrapperConfig.stackOverflow().baseUrl())
                .defaultUriVariables(Map.of(
                        "key", key,
                        "access_token", accessToken))
                .build();
    }

    @Bean
    public WebClient gitHubWebClient(ScrapperConfig scrapperConfig) {
        String token = scrapperConfig.github().token();
        String baseUrl = scrapperConfig.github().baseUrl();

        log.atDebug()
                .setMessage("GitHubClient initialized with baseUrl and token provided")
                .log();

        return WebClient.builder()
                .baseUrl(baseUrl)
                .defaultHeader(HttpHeaders.AUTHORIZATION, token.isEmpty() ? "" : "Bearer " + token)
                .build();
    }
}
