package backend.academy.scrapper.service.impl;

import backend.academy.scrapper.dto.LinkUpdate;
import backend.academy.scrapper.service.BatchNotificationService;
import backend.academy.scrapper.service.NotificationService;
import backend.academy.scrapper.service.NotificationSettingsService;
import backend.academy.scrapper.service.UserFilterService;
import java.util.List;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Primary;
import org.springframework.stereotype.Service;

@Slf4j
@Service
@Primary
@RequiredArgsConstructor
public class EnhancedNotificationService implements NotificationService {
    private final UserFilterService userFilterService;
    private final NotificationSettingsService notificationSettingsService;
    private final BatchNotificationService batchNotificationService;
    private final NotificationService delegateNotificationService;

    @Override
    public void sendNotification(LinkUpdate update) {
        List<Long> filteredChatIds = filterChatsByUserFilters(update);

        if (filteredChatIds.isEmpty()) {
            log.info("Все чаты отфильтрованы для уведомления от пользователя: {}", update.authorUsername());
            return;
        }

        List<Long> immediateChatIds = filteredChatIds.stream()
                .filter(notificationSettingsService::isImmediateMode)
                .collect(Collectors.toList());

        List<Long> batchChatIds = filteredChatIds.stream()
                .filter(chatId -> !notificationSettingsService.isImmediateMode(chatId))
                .collect(Collectors.toList());

        if (!immediateChatIds.isEmpty()) {
            LinkUpdate immediateUpdate = new LinkUpdate(
                    update.id(),
                    update.url(),
                    update.description(),
                    update.authorUsername(),
                    immediateChatIds
            );

            sendImmediateNotification(immediateUpdate);
        }

        if (!batchChatIds.isEmpty()) {
            LinkUpdate batchUpdate = new LinkUpdate(
                    update.id(),
                    update.url(),
                    update.description(),
                    update.authorUsername(),
                    batchChatIds
            );

            batchNotificationService.addToBatch(batchUpdate);
        }

        log.info("Обработано уведомление: {} immediate, {} batch, {} отфильтровано",
                immediateChatIds.size(), batchChatIds.size(),
                update.tgChatIds().size() - filteredChatIds.size());
    }

    private List<Long> filterChatsByUserFilters(LinkUpdate update) {
        String authorUsername = update.authorUsername();

        return update.tgChatIds().stream()
                .filter(chatId -> {
                    if (authorUsername == null || authorUsername.trim().isEmpty()) {
                        return true;
                    }

                    boolean isFiltered = userFilterService.isUsernameFiltered(chatId, authorUsername);
                    if (isFiltered) {
                        log.debug("Уведомление от пользователя {} отфильтровано для чата {}",
                                authorUsername, chatId);
                    }
                    return !isFiltered;
                })
                .collect(Collectors.toList());
    }

    private void sendImmediateNotification(LinkUpdate update) {
        try {
            delegateNotificationService.sendNotification(update);
            log.debug("Немедленное уведомление отправлено");
        } catch (Exception e) {
            log.error("Ошибка при отправке немедленного уведомления", e);
            throw e;
        }
    }
}
