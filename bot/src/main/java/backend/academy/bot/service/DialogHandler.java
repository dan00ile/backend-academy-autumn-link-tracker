package backend.academy.bot.service;

import backend.academy.bot.client.NotificationClient;
import backend.academy.bot.client.ScrapperClient;
import backend.academy.bot.dto.DialogData;
import backend.academy.bot.dto.TagResponse;
import backend.academy.bot.exception.InvalidLinkException;
import backend.academy.bot.exception.NoResponceException;
import backend.academy.bot.exception.TagAlreadyExistsException;
import backend.academy.bot.exception.TagNotFoundException;
import backend.academy.bot.repository.DialogRepository;
import backend.academy.bot.utils.DialogState;
import java.time.LocalTime;
import java.util.Arrays;
import java.util.List;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class DialogHandler {
    private final ScrapperClient scrapperClient;
    private final NotificationClient notificationClient;
    private final DialogRepository dialogRepository;
    private final MessageSender messageSender;

    void handleDialog(long chatId, String message, DialogData dialog) {
        if (dialog.state() == null) {
            messageSender.sendMessage(chatId, "Ошибка: состояние диалога не установлено.");
            dialogRepository.removeDialog(chatId);
            return;
        }

        switch (dialog.state()) {
            case WAITING_FOR_TRACK_LINK:
                if (message.isEmpty()) {
                    messageSender.sendMessage(chatId, "Ссылка не может быть пустой. Попробуйте снова.");
                    return;
                }
                dialog.link(message);
                dialog.state(DialogState.WAITING_FOR_TAGS);
                messageSender.sendMessage(chatId, "Введите теги (опционально, через пробел) или пропустите (/skip)");
                break;
            case WAITING_FOR_TAGS:
                if (!message.equals("/skip")) dialog.tags(Arrays.asList(message.split("\\s+")));
                dialog.state(DialogState.WAITING_FOR_FILTERS);
                messageSender.sendMessage(
                        chatId, "Настройте фильтры (опционально, через пробел) " + "или пропустите (/skip)");
                break;
            case WAITING_FOR_FILTERS:
                if (!message.equals("/skip")) dialog.filters(Arrays.asList(message.split("\\s+")));
                try {
                    scrapperClient.addLink(chatId, dialog.link(), dialog.tags(), dialog.filters());
                    messageSender.sendMessage(chatId, "Ссылка успешно добавлена!");
                } catch (Exception e) {
                    log.error("Ошибка при добавлении ссылки", e);
                    messageSender.sendMessage(chatId, "Ошибка: " + e.getMessage());
                }
                dialogRepository.removeDialog(chatId);
                break;
            case WAITING_FOR_UNTRACK_LINK:
                try {
                    scrapperClient.removeLink(chatId, message);
                    messageSender.sendMessage(chatId, "Ссылка удалена!");
                } catch (Exception e) {
                    messageSender.sendMessage(chatId, "Ошибка при удалении ссылки: " + e.getMessage());
                }
                dialogRepository.removeDialog(chatId);
                break;

            case WAITING_FOR_TAG_NAME:
                handleTagNameInput(chatId, message);
                break;
            case WAITING_FOR_LINK_TO_ADD_TAG:
                handleLinkForAddTagInput(chatId, message, dialog);
                break;
            case WAITING_FOR_TAG_TO_ADD:
                handleTagToAddInput(chatId, message, dialog);
                break;
            case WAITING_FOR_LINK_TO_REMOVE_TAG:
                handleLinkForRemoveTagInput(chatId, message, dialog);
                break;
            case WAITING_FOR_TAG_TO_REMOVE:
                handleTagToRemoveInput(chatId, message, dialog);
                break;
            case WAITING_FOR_LINK_ID:
                handleLinkIdInput(chatId, message);
                break;

            case WAITING_FOR_USERNAME_FILTER:
                handleUsernameFilterInput(chatId, message);
                break;
            case WAITING_FOR_USERNAME_FILTER_REMOVE:
                handleUsernameFilterRemoveInput(chatId, message);
                break;

            case WAITING_FOR_NOTIFICATION_MODE:
                handleNotificationModeInput(chatId, message);
                break;
            case WAITING_FOR_BATCH_TIME:
                handleBatchTimeInput(chatId, message);
                break;

            default:
                messageSender.sendMessage(chatId, "Неизвестное состояние диалога.");
                dialogRepository.removeDialog(chatId);
                break;
        }
    }

    private void handleTagNameInput(long chatId, String tagName) {
        try {
            TagResponse tagResponse = scrapperClient.createTag(chatId, tagName);
            dialogRepository.removeDialog(chatId);
            messageSender.sendMessage(
                    chatId, "Тег успешно создан: " + tagResponse.name() + " (ID: " + tagResponse.id() + ")");
        } catch (TagAlreadyExistsException e) {
            messageSender.sendMessage(chatId, "Такой тег уже существует. Введите другое название:");
        } catch (InvalidLinkException | NoResponceException e) {
            log.error("Ошибка при создании тега для чата {}", chatId, e);
            dialogRepository.removeDialog(chatId);
            messageSender.sendMessage(chatId, "Ошибка при создании тега: " + e.getMessage());
        }
    }

    private void handleLinkForAddTagInput(long chatId, String linkIdStr, DialogData dialog) {
        try {
            long linkId = Long.parseLong(linkIdStr);
            List<TagResponse> availableTags = scrapperClient.getAvailableTags(chatId, linkId);

            if (availableTags.isEmpty()) {
                dialogRepository.removeDialog(chatId);
                messageSender.sendMessage(chatId, "У вас нет доступных тегов для добавления к этой ссылке");
                return;
            }

            StringBuilder response = new StringBuilder("Выберите ID тега для добавления:\n");
            for (TagResponse tag : availableTags) {
                response.append("ID: ")
                        .append(tag.id())
                        .append(", Название: ")
                        .append(tag.name())
                        .append("\n");
            }

            dialog.state(DialogState.WAITING_FOR_TAG_TO_ADD);
            dialog.linkId(linkId);
            dialogRepository.addDialog(chatId, dialog);

            messageSender.sendMessage(chatId, response.toString());

        } catch (NumberFormatException e) {
            messageSender.sendMessage(chatId, "Неверный формат ID ссылки. Введите числовое значение:");
        } catch (InvalidLinkException | NoResponceException e) {
            log.error("Ошибка при получении тегов для ссылки {}", linkIdStr, e);
            dialogRepository.removeDialog(chatId);
            messageSender.sendMessage(chatId, "Ошибка при получении тегов: " + e.getMessage());
        }
    }

    private void handleTagToAddInput(long chatId, String tagIdStr, DialogData dialog) {
        try {
            long tagId = Long.parseLong(tagIdStr);
            long linkId = dialog.linkId();

            scrapperClient.addTagToLink(chatId, linkId, tagId);
            dialogRepository.removeDialog(chatId);
            messageSender.sendMessage(chatId, "Тег успешно добавлен к ссылке");

        } catch (NumberFormatException e) {
            messageSender.sendMessage(chatId, "Неверный формат ID тега. Введите числовое значение:");
        } catch (TagNotFoundException e) {
            messageSender.sendMessage(chatId, "Тег или ссылка не найдены. Проверьте ID и попробуйте снова.");
            dialogRepository.removeDialog(chatId);
        } catch (InvalidLinkException | NoResponceException e) {
            log.error("Ошибка при добавлении тега {} к ссылке {}", tagIdStr, dialog.linkId(), e);
            dialogRepository.removeDialog(chatId);
            messageSender.sendMessage(chatId, "Ошибка при добавлении тега: " + e.getMessage());
        }
    }

    private void handleLinkForRemoveTagInput(long chatId, String linkIdStr, DialogData dialog) {
        try {
            long linkId = Long.parseLong(linkIdStr);
            List<TagResponse> linkTags = scrapperClient.getTagsForLink(chatId, linkId);

            if (linkTags.isEmpty()) {
                dialogRepository.removeDialog(chatId);
                messageSender.sendMessage(chatId, "У этой ссылки нет тегов");
                return;
            }

            StringBuilder response = new StringBuilder("Выберите ID тега для удаления:\n");
            for (TagResponse tag : linkTags) {
                response.append("ID: ")
                        .append(tag.id())
                        .append(", Название: ")
                        .append(tag.name())
                        .append("\n");
            }

            dialog.state(DialogState.WAITING_FOR_TAG_TO_REMOVE);
            dialog.linkId(linkId);
            dialogRepository.addDialog(chatId, dialog);

            messageSender.sendMessage(chatId, response.toString());

        } catch (NumberFormatException e) {
            messageSender.sendMessage(chatId, "Неверный формат ID ссылки. Введите числовое значение:");
        } catch (InvalidLinkException | NoResponceException e) {
            log.error("Ошибка при получении тегов для ссылки {}", linkIdStr, e);
            dialogRepository.removeDialog(chatId);
            messageSender.sendMessage(chatId, "Ошибка при получении тегов: " + e.getMessage());
        }
    }

    private void handleTagToRemoveInput(long chatId, String tagIdStr, DialogData dialog) {
        try {
            long tagId = Long.parseLong(tagIdStr);
            long linkId = dialog.linkId();

            scrapperClient.removeTagFromLink(chatId, linkId, tagId);
            dialogRepository.removeDialog(chatId);
            messageSender.sendMessage(chatId, "Тег успешно удален у ссылки");

        } catch (NumberFormatException e) {
            messageSender.sendMessage(chatId, "Неверный формат ID тега. Введите числовое значение:");
        } catch (TagNotFoundException e) {
            messageSender.sendMessage(chatId, "Тег или ссылка не найдены. Проверьте ID и попробуйте снова.");
            dialogRepository.removeDialog(chatId);
        } catch (InvalidLinkException | NoResponceException e) {
            log.error("Ошибка при удалении тега {} у ссылки {}", tagIdStr, dialog.linkId(), e);
            dialogRepository.removeDialog(chatId);
            messageSender.sendMessage(chatId, "Ошибка при удалении тега: " + e.getMessage());
        }
    }

    private void handleLinkIdInput(long chatId, String linkIdStr) {
        try {
            long linkId = Long.parseLong(linkIdStr);
            List<TagResponse> linkTags = scrapperClient.getTagsForLink(chatId, linkId);

            if (linkTags.isEmpty()) {
                messageSender.sendMessage(chatId, "У этой ссылки нет тегов");
            } else {
                StringBuilder response = new StringBuilder("Теги для ссылки:\n");
                for (TagResponse tag : linkTags) {
                    response.append("ID: ")
                            .append(tag.id())
                            .append(", Название: ")
                            .append(tag.name())
                            .append("\n");
                }
                messageSender.sendMessage(chatId, response.toString());
            }

            dialogRepository.removeDialog(chatId);

        } catch (NumberFormatException e) {
            messageSender.sendMessage(chatId, "Неверный формат ID ссылки. Введите числовое значение:");
        } catch (InvalidLinkException | NoResponceException e) {
            log.error("Ошибка при получении тегов для ссылки {}", linkIdStr, e);
            dialogRepository.removeDialog(chatId);
            messageSender.sendMessage(chatId, "Ошибка при получении тегов: " + e.getMessage());
        }
    }

    private void handleUsernameFilterInput(long chatId, String username) {
        try {
            notificationClient.addUsernameFilter(chatId, username.trim());
            dialogRepository.removeDialog(chatId);
            messageSender.sendMessage(chatId, "✅ Фильтр для пользователя '" + username.trim() + "' успешно добавлен!");
        } catch (Exception e) {
            log.error("Ошибка при добавлении фильтра пользователя для чата {}: {}", chatId, e.getMessage());
            dialogRepository.removeDialog(chatId);
            messageSender.sendMessage(chatId, "❌ Ошибка при добавлении фильтра: " + e.getMessage());
        }
    }

    private void handleUsernameFilterRemoveInput(long chatId, String username) {
        try {
            notificationClient.removeUsernameFilter(chatId, username.trim());
            dialogRepository.removeDialog(chatId);
            messageSender.sendMessage(chatId, "✅ Фильтр для пользователя '" + username.trim() + "' успешно удален!");
        } catch (Exception e) {
            log.error("Ошибка при удалении фильтра пользователя для чата {}: {}", chatId, e.getMessage());
            dialogRepository.removeDialog(chatId);
            messageSender.sendMessage(chatId, "❌ Ошибка при удалении фильтра: " + e.getMessage());
        }
    }

    private void handleNotificationModeInput(long chatId, String mode) {
        String normalizedMode = mode.trim().toLowerCase();

        if (!normalizedMode.equals("immediate") && !normalizedMode.equals("batch")) {
            messageSender.sendMessage(chatId, "❌ Неверный режим. Введите 'immediate' или 'batch':");
            return;
        }

        try {
            notificationClient.setNotificationMode(chatId, normalizedMode);
            dialogRepository.removeDialog(chatId);

            String modeText = normalizedMode.equals("immediate") ?
                    "немедленные уведомления" : "дайджест раз в день";
            messageSender.sendMessage(chatId, "✅ Режим уведомлений изменен на: " + modeText);

            if (normalizedMode.equals("batch")) {
                messageSender.sendMessage(chatId, "💡 Для настройки времени дайджеста используйте /batchtime");
            }
        } catch (Exception e) {
            log.error("Ошибка при установке режима уведомлений для чата {}: {}", chatId, e.getMessage());
            dialogRepository.removeDialog(chatId);
            messageSender.sendMessage(chatId, "❌ Ошибка при установке режима: " + e.getMessage());
        }
    }

    private void handleBatchTimeInput(long chatId, String timeStr) {
        try {
            LocalTime batchTime = LocalTime.parse(timeStr.trim());
            notificationClient.setBatchTime(chatId, batchTime);
            dialogRepository.removeDialog(chatId);
            messageSender.sendMessage(chatId, "✅ Время дайджеста установлено на: " + batchTime);
        } catch (Exception e) {
            log.error("Ошибка при установке времени дайджеста для чата {}: {}", chatId, e.getMessage());
            messageSender.sendMessage(chatId, "❌ Неверный формат времени. Используйте формат HH:mm (например: 10:30):");
        }
    }
}
