package backend.academy.bot.client;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import backend.academy.bot.dto.LinksResponse;
import java.util.Collections;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.cache.CacheManager;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Primary;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.testcontainers.containers.GenericContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.utility.DockerImageName;

@SpringBootTest
@Testcontainers
@DirtiesContext
class ScrapperClientCacheTest {

    @Container
    static GenericContainer<?> redis = new GenericContainer<>(DockerImageName.parse("redis:7-alpine"))
            .withExposedPorts(6379);

    @DynamicPropertySource
    static void configureProperties(DynamicPropertyRegistry registry) {
        registry.add("app.redis.host", redis::getHost);
        registry.add("app.redis.port", () -> redis.getMappedPort(6379).toString());
    }

    @TestConfiguration
    static class TestConfig {
        @Bean
        @Primary
        public org.springframework.web.reactive.function.client.WebClient testWebClient() {
            return org.mockito.Mockito.mock(org.springframework.web.reactive.function.client.WebClient.class);
        }
    }

    @Autowired
    private ScrapperClient scrapperClient;

    @Autowired
    private CacheManager cacheManager;

    @Autowired
    private org.springframework.web.reactive.function.client.WebClient webClient;

    @Test
    void shouldCacheLinksResponse() {
        // given
        long chatId = 123L;
        LinksResponse mockResponse = new LinksResponse(Collections.emptyList(), 0);

        var uriSpecMock = org.mockito.Mockito.mock(org.springframework.web.reactive.function.client.WebClient.RequestHeadersUriSpec.class);
        var headerSpecMock = org.mockito.Mockito.mock(org.springframework.web.reactive.function.client.WebClient.RequestHeadersSpec.class);
        var responseSpecMock = org.mockito.Mockito.mock(org.springframework.web.reactive.function.client.WebClient.ResponseSpec.class);
        var monoMock = org.mockito.Mockito.mock(reactor.core.publisher.Mono.class);

        when(webClient.get()).thenReturn(uriSpecMock);
        when(uriSpecMock.uri("/links")).thenReturn(headerSpecMock);
        when(headerSpecMock.header("Tg-Chat-Id", String.valueOf(chatId))).thenReturn(headerSpecMock);
        when(headerSpecMock.accept(org.springframework.http.MediaType.APPLICATION_JSON)).thenReturn(headerSpecMock);
        when(headerSpecMock.retrieve()).thenReturn(responseSpecMock);
        when(responseSpecMock.onStatus(org.mockito.ArgumentMatchers.any(), org.mockito.ArgumentMatchers.any()))
                .thenReturn(responseSpecMock);
        when(responseSpecMock.bodyToMono(LinksResponse.class)).thenReturn(monoMock);
        when(monoMock.block()).thenReturn(mockResponse);

        LinksResponse response1 = scrapperClient.getLinks(chatId);

        assertEquals(mockResponse, response1);

        LinksResponse response2 = scrapperClient.getLinks(chatId);

        assertSame(response1, response2);

        verify(webClient, times(1)).get();

        var cache = cacheManager.getCache("links");
        assertEquals(mockResponse, cache.get(chatId).get());
    }

    @Test
    void shouldEvictCacheOnAddLink() {
        long chatId = 123L;
        LinksResponse mockResponse = new LinksResponse(Collections.emptyList(), 0);

        var cache = cacheManager.getCache("links");
        cache.put(chatId, mockResponse);
        assertEquals(mockResponse, cache.get(chatId).get());

        scrapperClient.addLink(chatId, "https://github.com/test/repo", Collections.emptyList(), Collections.emptyList());

        var cachedValue = cache.get(chatId);
        assertEquals(null, cachedValue);
    }

    @Test
    void shouldEvictCacheOnRemoveLink() {
        long chatId = 123L;
        LinksResponse mockResponse = new LinksResponse(Collections.emptyList(), 0);

        var cache = cacheManager.getCache("links");
        cache.put(chatId, mockResponse);
        assertEquals(mockResponse, cache.get(chatId).get());

        scrapperClient.removeLink(chatId, "https://github.com/test/repo");

        var cachedValue = cache.get(chatId);
        assertEquals(null, cachedValue);
    }
}
