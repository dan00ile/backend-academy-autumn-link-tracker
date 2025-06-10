package backend.academy.scrapper.controller;

import backend.academy.scrapper.dto.NotificationSettingsResponse;
import backend.academy.scrapper.entity.NotificationSettings;
import backend.academy.scrapper.service.NotificationSettingsService;
import java.time.LocalTime;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@Slf4j
@RestController
@RequestMapping("/scrapper/api/v1/notification-settings")
@RequiredArgsConstructor
public class NotificationSettingsController {

    private final NotificationSettingsService notificationSettingsService;

    @GetMapping("/{chatId}")
    public ResponseEntity<NotificationSettingsResponse> getNotificationSettings(@PathVariable Long chatId) {
        NotificationSettings settings = notificationSettingsService.getNotificationSettings(chatId);
        NotificationSettingsResponse response = mapToResponse(settings);
        return ResponseEntity.ok(response);
    }

    @PutMapping("/{chatId}/mode")
    public ResponseEntity<Void> setNotificationMode(@PathVariable Long chatId, @RequestParam String mode) {
        notificationSettingsService.setNotificationMode(chatId, mode);
        return ResponseEntity.ok().build();
    }

    @PutMapping("/{chatId}/batch-time")
    public ResponseEntity<Void> setBatchTime(@PathVariable Long chatId, @RequestParam String time) {
        LocalTime batchTime = LocalTime.parse(time);
        notificationSettingsService.setBatchTime(chatId, batchTime);
        return ResponseEntity.ok().build();
    }

    @PutMapping("/{chatId}/timezone")
    public ResponseEntity<Void> setTimezone(@PathVariable Long chatId, @RequestParam String timezone) {
        notificationSettingsService.setTimezone(chatId, timezone);
        return ResponseEntity.ok().build();
    }

    private NotificationSettingsResponse mapToResponse(NotificationSettings settings) {
        return new NotificationSettingsResponse(
                settings.chatId(),
                settings.notificationMode(),
                settings.batchTime(),
                settings.timezone(),
                settings.createdAt(),
                settings.updatedAt());
    }
}
