package backend.academy.scrapper.dto;

public record StackOverflowComment(
    int commentId,
    String body,
    long creationDate,
    StackOverflowUser owner
) {}
