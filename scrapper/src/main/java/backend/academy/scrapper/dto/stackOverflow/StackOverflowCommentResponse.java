package backend.academy.scrapper.dto.stackOverflow;

import java.util.List;

public record StackOverflowCommentResponse(
    List<StackOverflowComment> items
) {}
