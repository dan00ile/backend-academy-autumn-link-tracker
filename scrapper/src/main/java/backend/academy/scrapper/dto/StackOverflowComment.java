package backend.academy.scrapper.dto;

public record StackOverflowComment(
    int commentId,
    String body,
    int creationDate,
    StackOverflowUser owner
) {}
