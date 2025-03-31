package backend.academy.scrapper.client;

import backend.academy.scrapper.config.SystemConstants;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class ExternalApiClientFactoryImpl implements ExternalApiClientFactory {
    private final GitHubClient gitHubClient;
    private final StackOverflowClient stackOverflowClient;

    @Override
    public ExternalApiClient getClient(String url) {
        if (url.contains(SystemConstants.GITHUB_HOST)) {
            return gitHubClient;
        } else if (url.contains(SystemConstants.STACK_OVERFLOW_BASE_URL)) {
            return stackOverflowClient;
        } else {
            throw new IllegalArgumentException("Unsupported URL: " + url);
        }
    }
}
