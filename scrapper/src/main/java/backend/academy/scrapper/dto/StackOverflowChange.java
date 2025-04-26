package backend.academy.scrapper.dto;

import java.time.LocalDateTime;

public record StackOverflowChange(
    String type,
    String questionTitle,
    String username,
    LocalDateTime creationTime,
    String preview
) {}
