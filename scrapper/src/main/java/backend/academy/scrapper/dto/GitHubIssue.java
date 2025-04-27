package backend.academy.scrapper.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.time.LocalDateTime;
import java.util.Map;

public record GitHubIssue(
    String title,
    String body,
    @JsonProperty("created_at")
    LocalDateTime createdAt,
    @JsonProperty("updated_at")
    LocalDateTime updatedAt,
    GitHubUser user,
    @JsonProperty("pull_request")
    Object pullRequest


) {}
