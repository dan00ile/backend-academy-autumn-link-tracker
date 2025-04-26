package backend.academy.scrapper.dto;

public record StackOverflowAnswer(
    int answerId,
    String body,
    int creationDate,
    StackOverflowUser owner
) {}
