package backend.academy.scrapper.dto.stackOverflow;

public record StackOverflowQuestion(
    String title,
    long lastActivityDate
) {}
