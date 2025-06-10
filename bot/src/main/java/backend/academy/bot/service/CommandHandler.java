package backend.academy.bot.service;

import backend.academy.bot.client.NotificationClient;
import backend.academy.bot.client.ScrapperClient;
import backend.academy.bot.dto.DialogData;
import backend.academy.bot.dto.LinkResponse;
import backend.academy.bot.dto.LinksResponse;
import backend.academy.bot.dto.NotificationSettings;
import backend.academy.bot.dto.TagResponse;
import backend.academy.bot.exception.InvalidLinkException;
import backend.academy.bot.exception.NoResponceException;
import backend.academy.bot.repository.DialogRepository;
import backend.academy.bot.utils.BotCommands;
import backend.academy.bot.utils.DialogState;
import java.util.List;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.util.CollectionUtils;

@Slf4j
@Component
@RequiredArgsConstructor
public class CommandHandler {
    private final MessageSender messageSender;
    private final ScrapperClient scrapperClient;
    private final NotificationClient notificationClient;
    private final DialogRepository dialogRepository;

    public void handleCommand(long chatId, String message) {
        BotCommands command = BotCommands.fromString(message);
        if (command == null) {
            messageSender.sendMessage(chatId, "Неизвестная команда. Введите /help для списка команд.");
            return;
        }

        switch (command) {
            case START -> handleStart(chatId);
            case HELP -> handleHelp(chatId);
            case TRACK -> handleTrack(chatId);
            case UNTRACK -> handleUntrack(chatId);
            case LIST -> handleList(chatId);
            case CREATE_TAG -> handleCreateTag(chatId);
            case LIST_TAGS -> handleListTags(chatId);
            case ADD_TAG -> handleAddTag(chatId);
            case REMOVE_TAG -> handleRemoveTag(chatId);
            case TAGS_FOR_LINK -> handleTagsForLink(chatId);
            case ADD_FILTER -> handleAddFilter(chatId);
            case REMOVE_FILTER -> handleRemoveFilter(chatId);
            case LIST_FILTERS -> handleListFilters(chatId);
            case NOTIFICATION_MODE -> handleNotificationMode(chatId);
            case BATCH_TIME -> handleBatchTime(chatId);
            case NOTIFICATION_SETTINGS -> handleNotificationSettings(chatId);
        }
    }

    private String joinStrings(List<String> strings) {
        if (CollectionUtils.isEmpty(strings)) {
            return "";
        }

        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < strings.size(); i++) {
            sb.append(strings.get(i));
            if (i < strings.size() - 1) {
                sb.append(", ");
            }
        }
        return sb.toString();
    }

    private void handleStart(long chatId) {
        try {
            scrapperClient.registerChat(chatId);
            messageSender.sendMessage(chatId, "Добро пожаловать!");
        } catch (InvalidLinkException | NoResponceException e) {
            log.error("Ошибка при регистрации чата {}: {}", chatId, e.getMessage());
            messageSender.sendMessage(chatId, "Ошибка при регистрации. Попробуйте позже.");
        }
    }

    private void handleHelp(long chatId) {
        StringBuilder helpText = new StringBuilder("Доступные команды:\n");
        for (BotCommands cmd : BotCommands.values()) {
            helpText.append(cmd.command())
                    .append(" - ")
                    .append(cmd.description())
                    .append("\n");
        }
        messageSender.sendMessage(chatId, helpText.toString());
    }

    private void handleTrack(long chatId) {
        DialogData dialogData = new DialogData();
        dialogData.state(DialogState.WAITING_FOR_TRACK_LINK);
        dialogRepository.addDialog(chatId, dialogData);
        messageSender.sendMessage(chatId, "Введите ссылку для отслеживания");
    }

    private void handleUntrack(long chatId) {
        DialogData untrackDialogData = new DialogData();
        untrackDialogData.state(DialogState.WAITING_FOR_UNTRACK_LINK);
        dialogRepository.addDialog(chatId, untrackDialogData);
        messageSender.sendMessage(chatId, "Введите ссылку для удаления");
    }

    private String buildListLinks(List<LinkResponse> links) {
        StringBuilder response = new StringBuilder("Ваши ссылки:\n");
        for (LinkResponse link : links) {
            response.append("ID: ")
                    .append(link.id())
                    .append(", URL: ")
                    .append(link.url())
                    .append("\n");
            response.append("Теги: ");
            if (link.tags() != null && !link.tags().isEmpty()) {
                response.append(joinStrings(link.tags()));
            } else {
                response.append("нет");
            }
            response.append("\n");

            response.append("Фильтры: ");
            if (link.filters() != null && !link.filters().isEmpty()) {
                response.append(joinStrings(link.filters()));
            } else {
                response.append("нет");
            }
            response.append("\n\n");
        }
        return response.toString();
    }

    private void handleList(long chatId) {
        try {
            LinksResponse linksResponse = scrapperClient.getLinks(chatId);
            List<LinkResponse> links = linksResponse.links();
            if (links.isEmpty()) {
                messageSender.sendMessage(chatId, "Список пуст");
            } else {
                String response = buildListLinks(links);
                messageSender.sendMessage(chatId, response);
            }
        } catch (InvalidLinkException | NoResponceException e) {
            log.error("Ошибка при получении списка ссылок для чата {}: {}", chatId, e.getMessage());
            messageSender.sendMessage(chatId, "Ошибка при получении списка. Попробуйте позже.");
        }
    }

    private void handleCreateTag(long chatId) {
        DialogData dialogData = new DialogData();
        dialogData.state(DialogState.WAITING_FOR_TAG_NAME);
        dialogRepository.addDialog(chatId, dialogData);
        messageSender.sendMessage(chatId, "Введите название нового тега");
    }

    private void handleListTags(long chatId) {
        try {
            List<TagResponse> tags = scrapperClient.getAllTags(chatId);
            if (tags.isEmpty()) {
                messageSender.sendMessage(chatId, "У вас нет тегов");
            } else {
                StringBuilder response = new StringBuilder("Ваши теги:\n");
                for (TagResponse tag : tags) {
                    response.append("ID: ")
                            .append(tag.id())
                            .append(", Название: ")
                            .append(tag.name())
                            .append("\n");
                }
                messageSender.sendMessage(chatId, response.toString());
            }
        } catch (InvalidLinkException | NoResponceException e) {
            log.error("Ошибка при получении списка тегов для чата {}: {}", chatId, e.getMessage());
            messageSender.sendMessage(chatId, "Ошибка при получении списка тегов. Попробуйте позже.");
        }
    }

    private void handleAddTag(long chatId) {
        DialogData dialogData = new DialogData();
        dialogData.state(DialogState.WAITING_FOR_LINK_TO_ADD_TAG);
        dialogRepository.addDialog(chatId, dialogData);
        messageSender.sendMessage(chatId, "Введите ID ссылки, к которой нужно добавить тег");
    }

    private void handleRemoveTag(long chatId) {
        DialogData dialogData = new DialogData();
        dialogData.state(DialogState.WAITING_FOR_LINK_TO_REMOVE_TAG);
        dialogRepository.addDialog(chatId, dialogData);
        messageSender.sendMessage(chatId, "Введите ID ссылки, у которой нужно удалить тег");
    }

    private void handleTagsForLink(long chatId) {
        DialogData dialogData = new DialogData();
        dialogData.state(DialogState.WAITING_FOR_LINK_ID);
        dialogRepository.addDialog(chatId, dialogData);
        messageSender.sendMessage(chatId, "Введите URL ссылки для просмотра её тегов");
    }

    private void handleAddFilter(long chatId) {
        DialogData dialogData = new DialogData();
        dialogData.state(DialogState.WAITING_FOR_USERNAME_FILTER);
        dialogRepository.addDialog(chatId, dialogData);
        messageSender.sendMessage(chatId, "Введите имя пользователя для фильтрации (например: a.s.biryukov)");
    }

    private void handleRemoveFilter(long chatId) {
        DialogData dialogData = new DialogData();
        dialogData.state(DialogState.WAITING_FOR_USERNAME_FILTER_REMOVE);
        dialogRepository.addDialog(chatId, dialogData);
        messageSender.sendMessage(chatId, "Введите имя пользователя для удаления из фильтров");
    }

    private void handleListFilters(long chatId) {
        try {
            List<String> filters = notificationClient.getUsernameFilters(chatId);
            if (filters.isEmpty()) {
                messageSender.sendMessage(chatId, "У вас нет активных фильтров пользователей");
            } else {
                StringBuilder response = new StringBuilder("Ваши фильтры пользователей:\n");
                for (String username : filters) {
                    response.append("• ").append(username).append("\n");
                }
                messageSender.sendMessage(chatId, response.toString());
            }
        } catch (Exception e) {
            log.error("Ошибка при получении списка фильтров для чата {}: {}", chatId, e.getMessage());
            messageSender.sendMessage(chatId, "Ошибка при получении списка фильтров. Попробуйте позже.");
        }
    }

    private void handleNotificationMode(long chatId) {
        DialogData dialogData = new DialogData();
        dialogData.state(DialogState.WAITING_FOR_NOTIFICATION_MODE);
        dialogRepository.addDialog(chatId, dialogData);
        messageSender.sendMessage(
                chatId,
                "Выберите режим уведомлений:\n" + "• immediate - уведомления сразу\n"
                        + "• batch - дайджест раз в день\n\n"
                        + "Введите: immediate или batch");
    }

    private void handleBatchTime(long chatId) {
        DialogData dialogData = new DialogData();
        dialogData.state(DialogState.WAITING_FOR_BATCH_TIME);
        dialogRepository.addDialog(chatId, dialogData);
        messageSender.sendMessage(chatId, "Введите время для отправки дайджеста (в формате HH:mm, например: 10:00)");
    }

    private void handleNotificationSettings(long chatId) {
        try {
            NotificationSettings settings = notificationClient.getNotificationSettings(chatId);
            StringBuilder response = new StringBuilder("📋 Ваши настройки уведомлений:\n\n");
            String mode = settings.notificationMode();
            if (mode == null) {
                mode = "immediate";
            }
            response.append("🔔 Режим: ")
                    .append("immediate".equals(mode) ? "Немедленные уведомления" : "Дайджест раз в день")
                    .append("\n");

            if ("batch".equals(mode)) {
                response.append("⏰ Время дайджеста: ")
                        .append(settings.batchTime())
                        .append("\n");
                response.append("🌍 Временная зона: ")
                        .append(settings.timezone())
                        .append("\n");
            }

            messageSender.sendMessage(chatId, response.toString());
        } catch (Exception e) {
            log.error("Ошибка при получении настроек уведомлений для чата {}: {}", chatId, e.getMessage());
            messageSender.sendMessage(chatId, "Ошибка при получении настроек. Попробуйте позже.");
        }
    }
}
