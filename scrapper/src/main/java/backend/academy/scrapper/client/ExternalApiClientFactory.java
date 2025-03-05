package backend.academy.scrapper.client;

public interface ExternalApiClientFactory {
    ExternalApiClient getClient(String url);
}
