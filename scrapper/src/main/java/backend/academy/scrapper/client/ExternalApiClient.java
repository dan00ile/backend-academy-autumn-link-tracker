package backend.academy.scrapper.client;

import java.time.LocalDateTime;

public interface ExternalApiClient {
    LocalDateTime getLastUpdated(String url);
}
