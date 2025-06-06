package backend.academy.scrapper.dto;

public record StackOverflowQuestion(
    String title,
    long lastActivityDate
) {}
