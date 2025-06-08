package backend.academy.scrapper.dto;

import java.time.LocalDateTime;

public interface Change {
    String getType();

    String getTitle();

    String getUsername();

    LocalDateTime getCreationTime();

    String getPreview();

    String getDescription();
}
