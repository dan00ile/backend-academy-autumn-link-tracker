package backend.academy.scrapper.dto.github;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

public record GitHubUser(
        @NotBlank(message = "Логин пользователя обязателен")
                @Pattern(regexp = "^[a-zA-Z0-9._-]+$", message = "Логин содержит недопустимые символы")
                String login) {}
