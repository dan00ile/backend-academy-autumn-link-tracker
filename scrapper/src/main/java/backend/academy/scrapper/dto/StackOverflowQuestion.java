package backend.academy.scrapper.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

public record StackOverflowQuestion(
    String title,
    @JsonProperty("last_activity_date")
    long lastActivityDate
) {
}
