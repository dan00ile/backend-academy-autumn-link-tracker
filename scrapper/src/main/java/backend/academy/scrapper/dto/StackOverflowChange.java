package backend.academy.scrapper.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.time.LocalDateTime;

public record StackOverflowChange(
    String type,
    String questionTitle,
    String username,
    @JsonProperty("creation_time")
    LocalDateTime creationTime,
    String preview

) {}
