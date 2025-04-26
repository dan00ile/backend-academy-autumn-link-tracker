package backend.academy.scrapper.dto;

public record GitHubIssue(
    String title,
    String body,
    String createdAt,
    GitHubUser user,
    Map<String, Object> pullRequest
) {}
