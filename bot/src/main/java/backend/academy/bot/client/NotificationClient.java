package backend.academy.bot.client;

import backend.academy.bot.dto.NotificationSettings;
import java.time.LocalTime;
import java.util.List;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;

@Slf4j
@Component
@RequiredArgsConstructor
public class NotificationClient {

    private final WebClient webClient;

    @Value("${scrapper.base-url}")
    private String scrapperBaseUrl;

    public void addUsernameFilter(Long chatId, String username) {
        try {
            webClient
                    .post()
                    .uri(scrapperBaseUrl + "/user-filters/{chatId}/username?username={username}", chatId, username)
                    .retrieve()
                    .bodyToMono(Void.class)
                    .block();
            log.info("Добавлен фильтр пользователя {} для чата {}", username, chatId);
        } catch (Exception e) {
            log.error("Ошибка при добавлении фильтра пользователя", e);
            throw new RuntimeException("Не удалось добавить фильтр", e);
        }
    }

    public void removeUsernameFilter(Long chatId, String username) {
        try {
            webClient
                    .delete()
                    .uri(scrapperBaseUrl + "/user-filters/{chatId}/username?username={username}", chatId, username)
                    .retrieve()
                    .bodyToMono(Void.class)
                    .block();
            log.info("Удален фильтр пользователя {} для чата {}", username, chatId);
        } catch (Exception e) {
            log.error("Ошибка при удалении фильтра пользователя", e);
            throw new RuntimeException("Не удалось удалить фильтр", e);
        }
    }

    public List<String> getUsernameFilters(Long chatId) {
        try {
            return webClient
                    .get()
                    .uri(scrapperBaseUrl + "/user-filters/{chatId}/username", chatId)
                    .retrieve()
                    .bodyToMono(new ParameterizedTypeReference<List<String>>() {})
                    .block();
        } catch (Exception e) {
            log.error("Ошибка при получении фильтров пользователей", e);
            throw new RuntimeException("Не удалось получить фильтры", e);
        }
    }

    public NotificationSettings getNotificationSettings(Long chatId) {
        try {
            return webClient
                    .get()
                    .uri(scrapperBaseUrl + "/notification-settings/{chatId}", chatId)
                    .retrieve()
                    .bodyToMono(NotificationSettings.class)
                    .block();
        } catch (Exception e) {
            log.error("Ошибка при получении настроек уведомлений", e);
            throw new RuntimeException("Не удалось получить настройки", e);
        }
    }

    public void setNotificationMode(Long chatId, String mode) {
        try {
            webClient
                    .put()
                    .uri(scrapperBaseUrl + "/notification-settings/{chatId}/mode?mode={mode}", chatId, mode)
                    .retrieve()
                    .bodyToMono(Void.class)
                    .block();
            log.info("Установлен режим уведомлений {} для чата {}", mode, chatId);
        } catch (Exception e) {
            log.error("Ошибка при установке режима уведомлений", e);
            throw new RuntimeException("Не удалось установить режим", e);
        }
    }

    public void setBatchTime(Long chatId, LocalTime time) {
        try {
            webClient
                    .put()
                    .uri(
                            scrapperBaseUrl + "/notification-settings/{chatId}/batch-time?time={time}",
                            chatId,
                            time.toString())
                    .retrieve()
                    .bodyToMono(Void.class)
                    .block();
            log.info("Установлено время дайджеста {} для чата {}", time, chatId);
        } catch (Exception e) {
            log.error("Ошибка при установке времени дайджеста", e);
            throw new RuntimeException("Не удалось установить время", e);
        }
    }
}
