package backend.academy.bot.dto;

import java.time.LocalDateTime;
import java.time.LocalTime;

public record NotificationSettings(
        Long chatId,
        String notificationMode,
        LocalTime batchTime,
        String timezone,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {} 