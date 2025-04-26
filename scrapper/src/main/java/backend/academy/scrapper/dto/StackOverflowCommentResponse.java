package backend.academy.scrapper.dto;

import java.util.List;

public record StackOverflowCommentResponse(
    List<StackOverflowComment> items
) {}
