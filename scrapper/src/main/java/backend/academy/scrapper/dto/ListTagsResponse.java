package backend.academy.scrapper.dto;

import java.util.List;

public record ListTagsResponse(List<TagResponse> tags, int size) {
}
