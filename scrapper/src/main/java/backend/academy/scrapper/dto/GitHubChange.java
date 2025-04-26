package backend.academy.scrapper.dto;

import java.time.LocalDateTime;

public record GitHubChange(
    String type,
    String title,
    String username,
    LocalDateTime creationTime,
    String preview
) {}
