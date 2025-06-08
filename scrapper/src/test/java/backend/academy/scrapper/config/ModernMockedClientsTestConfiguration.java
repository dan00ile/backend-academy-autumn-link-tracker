package backend.academy.scrapper.config;

import backend.academy.scrapper.client.GitHubClient;
import backend.academy.scrapper.client.StackOverflowClient;
import backend.academy.scrapper.sheduler.LinkChecker;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Primary;
import org.springframework.context.annotation.Profile;

import java.time.LocalDateTime;
import java.util.Collections;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

@TestConfiguration
@Profile("test")
public class ModernMockedClientsTestConfiguration {

    @Bean
    @Primary
    public GitHubClient mockGitHubClient() {
        GitHubClient mock = mock(GitHubClient.class);
        when(mock.getLastUpdated(anyString())).thenReturn(LocalDateTime.now());
        when(mock.getNewChanges(anyString(), any(LocalDateTime.class)))
            .thenReturn(Collections.emptyList());
        return mock;
    }

    @Bean
    @Primary
    public StackOverflowClient mockStackOverflowClient() {
        StackOverflowClient mock = mock(StackOverflowClient.class);
        when(mock.getLastUpdated(anyString())).thenReturn(LocalDateTime.now());
        when(mock.getNewChanges(anyString(), any(LocalDateTime.class)))
            .thenReturn(Collections.emptyList());
        return mock;
    }

    @Bean
    @Primary
    public LinkChecker mockLinkChecker() {
        LinkChecker mock = mock(LinkChecker.class);

        when(mock.checkAndGetLastUpdated(anyString())).thenAnswer(invocation -> {
            String url = invocation.getArgument(0);

            if (url.contains("github.com") ||
                url.contains("stackoverflow.com") ||
                url.contains("example.org") ||
                url.contains("example.com")) {
                return LocalDateTime.now();
            }

            throw new IllegalArgumentException("Неподдерживаемый URL: " + url);
        });

        return mock;
    }
}
