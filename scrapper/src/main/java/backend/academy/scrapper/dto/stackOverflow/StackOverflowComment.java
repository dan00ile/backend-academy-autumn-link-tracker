package backend.academy.scrapper.dto.stackOverflow;

public record StackOverflowComment(
    int commentId,
    String body,
    long creationDate,
    StackOverflowUser owner
) {}
