package backend.academy.scrapper.dto.stackOverflow;

public record StackOverflowAnswer(
    int answerId,
    String body,
    long creationDate,
    StackOverflowUser owner
) {}
