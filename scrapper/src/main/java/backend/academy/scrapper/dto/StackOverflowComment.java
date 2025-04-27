package backend.academy.scrapper.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

public record StackOverflowComment(
    int commentId,
    String body,
    @JsonProperty("creation_date")
    long creationDate,
    StackOverflowUser owner
) {}
