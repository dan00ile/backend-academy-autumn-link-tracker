package backend.academy.scrapper.service.impl;

import backend.academy.scrapper.dto.LinkUpdate;
import backend.academy.scrapper.entity.NotificationSettings;
import backend.academy.scrapper.service.BatchNotificationService;
import backend.academy.scrapper.service.NotificationService;
import backend.academy.scrapper.service.NotificationSettingsService;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.time.LocalTime;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.beans.factory.annotation.Qualifier;

@Slf4j
@Service
public class BatchNotificationServiceImpl implements BatchNotificationService {

    private static final String BATCH_NOTIFICATIONS_KEY = "batch_notifications:";

    private final RedisTemplate<String, Object> redisTemplate;
    private final ObjectMapper objectMapper;
    private final NotificationSettingsService notificationSettingsService;
    private final NotificationService notificationService;

    public BatchNotificationServiceImpl(
            RedisTemplate<String, Object> redisTemplate,
            ObjectMapper objectMapper,
            NotificationSettingsService notificationSettingsService,
            @Qualifier("delegateNotificationService") NotificationService notificationService) {
        this.redisTemplate = redisTemplate;
        this.objectMapper = objectMapper;
        this.notificationSettingsService = notificationSettingsService;
        this.notificationService = notificationService;
    }

    @Override
    public void addToBatch(LinkUpdate update) {
        try {
            for (Long chatId : update.tgChatIds()) {
                String redisKey = BATCH_NOTIFICATIONS_KEY + chatId;
                String notificationJson = objectMapper.writeValueAsString(update);
                redisTemplate.opsForList().rightPush(redisKey, notificationJson);
            }

            log.info("Добавлено уведомление в батч для чатов: {}", update.tgChatIds());
        } catch (JsonProcessingException e) {
            log.error("Ошибка сериализации уведомления в JSON", e);
            throw new RuntimeException("Не удалось добавить уведомление в батч", e);
        }
    }

    @Override
    public void sendBatchForChat(Long chatId) {
        try {
            String redisKey = BATCH_NOTIFICATIONS_KEY + chatId;
            List<Object> notifications = redisTemplate.opsForList().range(redisKey, 0, -1);

            if (notifications == null || notifications.isEmpty()) {
                log.debug("Нет накопленных уведомлений для чата {}", chatId);
                return;
            }

            List<LinkUpdate> updates = new ArrayList<>();
            for (Object notificationObj : notifications) {
                try {
                    LinkUpdate update = objectMapper.readValue(notificationObj.toString(), LinkUpdate.class);
                    updates.add(update);
                } catch (JsonProcessingException e) {
                    log.warn("Не удалось десериализовать уведомление для чата {}: {}", chatId, e.getMessage());
                }
            }

            if (!updates.isEmpty()) {
                String digestMessage = createDigestMessage(updates);

                LinkUpdate digestUpdate = new LinkUpdate(
                        null,
                        "Сводка обновлений",
                        digestMessage,
                        null,
                        List.of(chatId)
                );

                notificationService.sendNotification(digestUpdate);

                redisTemplate.delete(redisKey);

                log.info("Отправлен дайджест из {} уведомлений для чата {}", updates.size(), chatId);
            }
        } catch (Exception e) {
            log.error("Ошибка при отправке батча для чата {}", chatId, e);
        }
    }

    @Override
    public void sendScheduledBatches() {
        List<NotificationSettings> batchSettings = notificationSettingsService.getAllBatchModeSettings();

        for (NotificationSettings settings : batchSettings) {
            try {
                if (shouldSendBatchNow(settings)) {
                    sendBatchForChat(settings.chatId());
                }
            } catch (Exception e) {
                log.error("Ошибка при отправке запланированного батча для чата {}", settings.chatId(), e);
            }
        }
    }

    @Override
    public List<LinkUpdate> getBatchedNotifications(Long chatId) {
        try {
            String redisKey = BATCH_NOTIFICATIONS_KEY + chatId;
            List<Object> notifications = redisTemplate.opsForList().range(redisKey, 0, -1);

            if (notifications == null) {
                return new ArrayList<>();
            }

            List<LinkUpdate> updates = new ArrayList<>();
            for (Object notificationObj : notifications) {
                try {
                    LinkUpdate update = objectMapper.readValue(notificationObj.toString(), LinkUpdate.class);
                    updates.add(update);
                } catch (JsonProcessingException e) {
                    log.warn("Не удалось десериализовать уведомление: {}", e.getMessage());
                }
            }

            return updates;
        } catch (Exception e) {
            log.error("Ошибка при получении накопленных уведомлений для чата {}", chatId, e);
            return new ArrayList<>();
        }
    }

    @Override
    public void clearBatchForChat(Long chatId) {
        String redisKey = BATCH_NOTIFICATIONS_KEY + chatId;
        redisTemplate.delete(redisKey);
        log.info("Очищен батч уведомлений для чата {}", chatId);
    }

    private String createDigestMessage(List<LinkUpdate> updates) {
        StringBuilder digest = new StringBuilder("📊 Дайджест обновлений за период:\n\n");

        Map<String, List<LinkUpdate>> byUrl = updates.stream()
                .collect(Collectors.groupingBy(LinkUpdate::url));

        int updateNumber = 1;
        for (Map.Entry<String, List<LinkUpdate>> entry : byUrl.entrySet()) {
            String url = entry.getKey();
            List<LinkUpdate> urlUpdates = entry.getValue();

            digest.append(String.format("%d. %s (%d обновлений)\n", updateNumber++, url, urlUpdates.size()));

            Map<String, List<LinkUpdate>> byAuthor = urlUpdates.stream()
                    .collect(Collectors.groupingBy(update ->
                            update.authorUsername() != null ? update.authorUsername() : "Неизвестный автор"));

            for (Map.Entry<String, List<LinkUpdate>> authorEntry : byAuthor.entrySet()) {
                String author = authorEntry.getKey();
                List<LinkUpdate> authorUpdates = authorEntry.getValue();

                if (authorUpdates.size() > 1) {
                    digest.append(String.format("   👤 %s (%d обновлений):\n", author, authorUpdates.size()));
                } else {
                    digest.append(String.format("   👤 %s:\n", author));
                }

                for (LinkUpdate update : authorUpdates) {
                    if (update.description() != null && !update.description().isEmpty()) {
                        String shortDescription = update.description().length() > 100
                                ? update.description().substring(0, 100) + "..."
                                : update.description();
                        digest.append("      • ").append(shortDescription).append("\n");
                    }
                }
            }
            digest.append("\n");
        }

        return digest.toString();
    }

    private boolean shouldSendBatchNow(NotificationSettings settings) {
        LocalTime batchTime = settings.batchTime();
        ZoneId timezone = ZoneId.of(settings.timezone());

        ZonedDateTime now = ZonedDateTime.now(timezone);
        LocalTime currentTime = now.toLocalTime();

        return Math.abs(currentTime.toSecondOfDay() - batchTime.toSecondOfDay()) <= 300;
    }
}
