package backend.academy.scrapper.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

public record StackOverflowAnswer(
    int answerId,
    String body,
    @JsonProperty("creation_date")
    long creationDate,
    StackOverflowUser owner
) {}
