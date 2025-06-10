package backend.academy.scrapper.config;

import jakarta.validation.constraints.NotEmpty;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

@Validated
@ConfigurationProperties(prefix = "app", ignoreUnknownFields = false)
public record ScrapperConfig(
        GithubCredentials github,
        StackOverflowCredentials stackOverflow,
        BotCredentials bot,
        DataBaseCredentials database,
        SchedulerCredentials scheduler,
        String accessType,
        @NotEmpty String messageTransport,
        KafkaConfig kafka,
        NotificationConfig notification) {
    public record GithubCredentials(@NotEmpty String baseUrl, @NotEmpty String token) {}

    public record StackOverflowCredentials(
            @NotEmpty String baseUrl, @NotEmpty String key, @NotEmpty String accessToken) {}

    public record BotCredentials(@NotEmpty String baseUrl, int updateRate) {}

    public record DataBaseCredentials(@NotEmpty int batchSize) {}

    public record KafkaConfig(@NotEmpty String bootstrapServers, TopicConfig topic, ProducerConfig producer) {}

    public record TopicConfig(@NotEmpty String linkUpdates, @NotEmpty String deadLetterQueue) {}

    public record ProducerConfig(@NotEmpty String clientId) {}

    public record SchedulerCredentials(int threadCount, int queueCapacity) {}

    public record NotificationConfig(FallbackConfig fallback) {}

    public record FallbackConfig(boolean enabled) {}
}
