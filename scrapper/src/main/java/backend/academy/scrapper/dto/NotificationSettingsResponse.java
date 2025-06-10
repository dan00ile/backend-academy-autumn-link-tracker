package backend.academy.scrapper.dto;

import java.time.LocalDateTime;
import java.time.LocalTime;

public record NotificationSettingsResponse(
        Long chatId,
        String notificationMode,
        LocalTime batchTime,
        String timezone,
        LocalDateTime createdAt,
        LocalDateTime updatedAt) {}
