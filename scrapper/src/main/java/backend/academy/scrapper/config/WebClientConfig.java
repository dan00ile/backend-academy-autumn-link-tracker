package backend.academy.scrapper.config;

import io.netty.channel.ChannelOption;
import io.netty.handler.timeout.ReadTimeoutHandler;
import io.netty.handler.timeout.WriteTimeoutHandler;
import java.util.Map;
import java.util.concurrent.TimeUnit;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpHeaders;
import org.springframework.http.client.reactive.ReactorClientHttpConnector;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.netty.http.client.HttpClient;

@Slf4j
@Configuration
public class WebClientConfig {
    
    private HttpClient createHttpClientWithTimeouts() {
        return HttpClient.create()
                .option(ChannelOption.CONNECT_TIMEOUT_MILLIS, 30000)
                .doOnConnected(conn -> conn
                        .addHandlerLast(new ReadTimeoutHandler(30, TimeUnit.SECONDS))
                        .addHandlerLast(new WriteTimeoutHandler(30, TimeUnit.SECONDS)));
    }
    
    @Bean
    public WebClient stackOverflowWebClient(ScrapperConfig scrapperConfig) {
        String accessToken = scrapperConfig.stackOverflow().accessToken();
        String key = scrapperConfig.stackOverflow().key();

        log.atDebug()
                .setMessage("StackOverflowClient initialized with baseUrl and token provided")
                .log();

        return WebClient.builder()
                .baseUrl(scrapperConfig.stackOverflow().baseUrl())
                .clientConnector(new ReactorClientHttpConnector(createHttpClientWithTimeouts()))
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
                .clientConnector(new ReactorClientHttpConnector(createHttpClientWithTimeouts()))
                .defaultHeader(HttpHeaders.AUTHORIZATION, token.isEmpty() ? "" : "Bearer " + token)
                .build();
    }
    
    @Bean
    public WebClient botWebClient(ScrapperConfig scrapperConfig) {
        log.atDebug()
                .setMessage("BotClient initialized with baseUrl")
                .log();

        return WebClient.builder()
                .baseUrl(scrapperConfig.bot().baseUrl())
                .clientConnector(new ReactorClientHttpConnector(createHttpClientWithTimeouts()))
                .build();
    }
}
