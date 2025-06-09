package backend.academy.scrapper.service.impl;

import backend.academy.scrapper.entity.NotificationSettings;
import backend.academy.scrapper.repository.NotificationSettingsRepository;
import backend.academy.scrapper.service.NotificationSettingsService;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Service
@RequiredArgsConstructor
public class NotificationSettingsServiceImpl implements NotificationSettingsService {

    private final NotificationSettingsRepository notificationSettingsRepository;

    @Override
    public NotificationSettings getNotificationSettings(Long chatId) {
        return notificationSettingsRepository.findByChatId(chatId)
                .orElse(createDefaultSettings(chatId));
    }

    @Override
    @Transactional
    public void setNotificationMode(Long chatId, String mode) {
        NotificationSettings settings = getNotificationSettings(chatId);
        settings.notificationMode(mode);
        settings.updatedAt(LocalDateTime.now());

        if (settings.chatId() == null) {
            settings.chatId(chatId);
            settings.createdAt(LocalDateTime.now());
        }

        notificationSettingsRepository.save(settings);
        log.info("Установлен режим уведомлений {} для чата {}", mode, chatId);
    }

    @Override
    @Transactional
    public void setBatchTime(Long chatId, LocalTime batchTime) {
        NotificationSettings settings = getNotificationSettings(chatId);
        settings.batchTime(batchTime);
        settings.updatedAt(LocalDateTime.now());

        if (settings.chatId() == null) {
            settings.chatId(chatId);
            settings.createdAt(LocalDateTime.now());
        }

        notificationSettingsRepository.save(settings);
        log.info("Установлено время дайджеста {} для чата {}", batchTime, chatId);
    }

    @Override
    @Transactional
    public void setTimezone(Long chatId, String timezone) {
        NotificationSettings settings = getNotificationSettings(chatId);
        settings.timezone(timezone);
        settings.updatedAt(LocalDateTime.now());

        if (settings.chatId() == null) {
            settings.chatId(chatId);
            settings.createdAt(LocalDateTime.now());
        }

        notificationSettingsRepository.save(settings);
        log.info("Установлена временная зона {} для чата {}", timezone, chatId);
    }

    @Override
    public List<NotificationSettings> getAllBatchModeSettings() {
        return notificationSettingsRepository.findAllBatchModeSettings();
    }

    @Override
    public boolean isImmediateMode(Long chatId) {
        NotificationSettings settings = getNotificationSettings(chatId);
        return "immediate".equals(settings.notificationMode());
    }

    private NotificationSettings createDefaultSettings(Long chatId) {
        return NotificationSettings.builder()
                .chatId(chatId)
                .notificationMode("immediate")
                .batchTime(LocalTime.of(10, 0))
                .timezone("UTC")
                .build();
    }
}
