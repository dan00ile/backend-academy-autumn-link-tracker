package backend.academy.scrapper.client;

import java.time.LocalDateTime;
import java.util.List;

public interface ExternalApiClient {
    LocalDateTime getLastUpdated(String url);

    List<?> getNewChanges(String url, LocalDateTime since);
}
