package backend.academy.bot.dto;

import java.util.List;

public record LinksResponse(List<LinkResponse> links, int size) {}
