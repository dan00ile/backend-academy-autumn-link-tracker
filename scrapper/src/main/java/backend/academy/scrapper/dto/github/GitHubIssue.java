package backend.academy.scrapper.dto.github;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PastOrPresent;
import java.time.LocalDateTime;

public record GitHubIssue(
        @NotBlank(message = "Заголовок issue не может быть пустым") String title,
        String body,
        @NotNull(message = "Дата создания обязательна")
                @PastOrPresent(message = "Дата создания не может быть в будущем")
                LocalDateTime createdAt,
        @NotNull(message = "Дата обновления обязательна")
                @PastOrPresent(message = "Дата обновления не может быть в будущем")
                LocalDateTime updatedAt,
        @Valid @NotNull(message = "Пользователь обязателен") GitHubUser user,
        Object pullRequest) {}
