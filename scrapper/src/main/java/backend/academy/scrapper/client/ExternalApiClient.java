package backend.academy.scrapper.client;

import backend.academy.scrapper.dto.Change;
import java.time.LocalDateTime;
import java.util.List;

public interface ExternalApiClient {
    LocalDateTime getLastUpdated(String url);

    List<? extends Change> getNewChanges(String url, LocalDateTime since);
}
