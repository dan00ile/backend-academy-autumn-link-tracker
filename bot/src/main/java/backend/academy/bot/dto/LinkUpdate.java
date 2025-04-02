package backend.academy.bot.dto;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import java.util.List;

// Комменты из-за этого непонятного Spotless
public record LinkUpdate(
        // Long id,
        @NotNull(message = "URL не может быть null") String url,
        // String description,
        @NotNull(message = "Список chatIds не может быть null")
                @NotEmpty(message = "Список chatIds не может быть пустым")
                List<Long> tgChatIds) {}
