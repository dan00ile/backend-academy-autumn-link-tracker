package backend.academy.bot.config;

import jakarta.validation.constraints.NotEmpty;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

@Validated
@ConfigurationProperties(prefix = "app", ignoreUnknownFields = false)
public record BotConfig(
        @NotEmpty String telegramToken,
        @NotEmpty String messageTransport,
        KafkaConfig kafka,
        RedisConfig redis) {

    public record KafkaConfig(
            @NotEmpty String bootstrapServers,
            TopicConfig topic,
            ConsumerConfig consumer) {}

    public record TopicConfig(
            @NotEmpty String linkUpdates,
            @NotEmpty String deadLetterQueue) {}

    public record ConsumerConfig(
            @NotEmpty String groupId,
            @NotEmpty String clientId) {}

    public record RedisConfig(
            @NotEmpty String host,
            int port,
            CacheConfig cache) {}

    public record CacheConfig(int ttl) {}
}
