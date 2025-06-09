package backend.academy.scrapper.dto;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import java.util.List;

public record LinkUpdate(
        Long id,
        @NotNull(message = "URL не может быть null") String url,
        String description,
        String authorUsername,
        @NotNull(message = "Список chatIds не может быть null")
                @NotEmpty(message = "Список chatIds не может быть пустым")
                List<Long> tgChatIds) {}
