package backend.academy.scrapper.client;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class ExternalApiClientFactoryImpl implements ExternalApiClientFactory {
    private final GitHubClient gitHubClient;
    private final StackOverflowClient stackOverflowClient;

    @Override
    public ExternalApiClient getClient(String url) {
        if (url.contains("github.com")) {
            return gitHubClient;
        } else if (url.contains("stackoverflow.com")) {
            return stackOverflowClient;
        } else {
            throw new IllegalArgumentException("Unsupported URL: " + url);
        }
    }
}
