package backend.academy.scrapper.dto;

public record StackOverflowAnswer(
    int answerId,
    String body,
    long creationDate,
    StackOverflowUser owner
) {}
