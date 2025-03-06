package backend.academy.scrapper;

import jakarta.validation.constraints.NotEmpty;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

@Validated
@ConfigurationProperties(prefix = "app", ignoreUnknownFields = false)
public record ScrapperConfig(GithubCredentials github, StackOverflowCredentials stackOverflow) {
    public record GithubCredentials(@NotEmpty String baseUrl, @NotEmpty String token) {
    }

    public record StackOverflowCredentials(@NotEmpty String baseUrl, @NotEmpty String key,
                                           @NotEmpty String accessToken) {
    }
}
