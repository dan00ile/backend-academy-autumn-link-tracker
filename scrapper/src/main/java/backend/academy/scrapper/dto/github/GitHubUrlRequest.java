package backend.academy.scrapper.dto.github;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

public record GitHubUrlRequest(
        @NotBlank(message = "URL не может быть пустым")
                @Pattern(
                        regexp = "^https://github\\.com/[a-zA-Z0-9._-]+/[a-zA-Z0-9._-]+(/.*)?$",
                        message = "URL должен быть корректной ссылкой на GitHub репозиторий")
                String url) {}
