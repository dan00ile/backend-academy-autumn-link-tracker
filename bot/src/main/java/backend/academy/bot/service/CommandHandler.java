package backend.academy.bot.service;

import backend.academy.bot.client.ScrapperClient;
import backend.academy.bot.dto.DialogData;
import backend.academy.bot.dto.LinkResponse;
import backend.academy.bot.dto.LinksResponse;
import backend.academy.bot.dto.TagResponse;
import backend.academy.bot.exception.InvalidLinkException;
import backend.academy.bot.exception.NoResponceException;
import backend.academy.bot.exception.TagAlreadyExistsException;
import backend.academy.bot.exception.TagNotFoundException;
import backend.academy.bot.repository.DialogRepository;
import backend.academy.bot.utils.BotCommand;
import backend.academy.bot.utils.DialogState;
import java.util.List;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class CommandHandler {
    private final MessageSender messageSender;
    private final ScrapperClient scrapperClient;
    private final DialogRepository dialogRepository;

    public void handleCommand(long chatId, String message) {
        BotCommand command = BotCommand.fromString(message);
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
        }
    }

    private DialogData getDialogDataSafe(long chatId) {
        try {
            return dialogRepository.findByChatId(chatId).orElse(null);
        } catch (Exception e) {
            log.error("Ошибка при получении данных диалога для чата {}: {}", chatId, e.getMessage());
            return null;
        }
    }

    private String joinStrings(List<String> strings, String delimiter) {
        if (strings == null || strings.isEmpty()) {
            return "";
        }

        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < strings.size(); i++) {
            sb.append(strings.get(i));
            if (i < strings.size() - 1) {
                sb.append(delimiter);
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
        for (BotCommand cmd : BotCommand.values()) {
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

    private void handleList(long chatId) {
        try {
            LinksResponse linksResponse = scrapperClient.getLinks(chatId);
            List<LinkResponse> links = linksResponse.links();
            if (links.isEmpty()) {
                messageSender.sendMessage(chatId, "Список пуст");
            } else {
                StringBuilder response = new StringBuilder("Ваши ссылки:\n");
                for (LinkResponse link : links) {
                    response.append("ID: ").append(link.id())
                           .append(", URL: ").append(link.url()).append("\n");
                    response.append("Теги: ");
                    if (link.tags() != null && !link.tags().isEmpty()) {
                        response.append(joinStrings(link.tags(), ", "));
                    } else {
                        response.append("нет");
                    }
                    response.append("\n");

                    response.append("Фильтры: ");
                    if (link.filters() != null && !link.filters().isEmpty()) {
                        response.append(joinStrings(link.filters(), ", "));
                    } else {
                        response.append("нет");
                    }
                    response.append("\n\n");
                }
                messageSender.sendMessage(chatId, response.toString());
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
                    response.append("ID: ").append(tag.id())
                           .append(", Название: ").append(tag.name()).append("\n");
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

    private void handleTagNameInput(long chatId, String tagName, DialogData dialogData) {
        try {
            TagResponse tagResponse = scrapperClient.createTag(chatId, tagName);
            dialogRepository.removeDialog(chatId);
            messageSender.sendMessage(chatId, "Тег успешно создан: " + tagResponse.name() + " (ID: " + tagResponse.id() + ")");
        } catch (TagAlreadyExistsException e) {
            messageSender.sendMessage(chatId, "Такой тег уже существует. Введите другое название:");
        } catch (InvalidLinkException | NoResponceException e) {
            log.error("Ошибка при создании тега для чата {}: {}", chatId, e.getMessage());
            dialogRepository.removeDialog(chatId);
            messageSender.sendMessage(chatId, "Ошибка при создании тега: " + e.getMessage());
        }
    }

    private void handleLinkForAddTagInput(long chatId, String linkIdStr, DialogData dialogData) {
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
                response.append("ID: ").append(tag.id())
                       .append(", Название: ").append(tag.name()).append("\n");
            }

            dialogData.state(DialogState.WAITING_FOR_TAG_TO_ADD);
            dialogData.linkId(linkId);
            dialogRepository.addDialog(chatId, dialogData);

            messageSender.sendMessage(chatId, response.toString());

        } catch (NumberFormatException e) {
            messageSender.sendMessage(chatId, "Неверный формат ID ссылки. Введите числовое значение:");
        } catch (InvalidLinkException | NoResponceException e) {
            log.error("Ошибка при получении тегов для ссылки {}: {}", linkIdStr, e.getMessage());
            dialogRepository.removeDialog(chatId);
            messageSender.sendMessage(chatId, "Ошибка при получении тегов: " + e.getMessage());
        }
    }

    private void handleTagToAddInput(long chatId, String tagIdStr, DialogData dialogData) {
        try {
            long tagId = Long.parseLong(tagIdStr);
            long linkId = dialogData.linkId();

            scrapperClient.addTagToLink(chatId, linkId, tagId);
            dialogRepository.removeDialog(chatId);
            messageSender.sendMessage(chatId, "Тег успешно добавлен к ссылке");

        } catch (NumberFormatException e) {
            messageSender.sendMessage(chatId, "Неверный формат ID тега. Введите числовое значение:");
        } catch (TagNotFoundException e) {
            messageSender.sendMessage(chatId, "Тег или ссылка не найдены. Проверьте ID и попробуйте снова.");
            dialogRepository.removeDialog(chatId);
        } catch (InvalidLinkException | NoResponceException e) {
            log.error("Ошибка при добавлении тега {} к ссылке {}: {}", tagIdStr, dialogData.linkId(), e.getMessage());
            dialogRepository.removeDialog(chatId);
            messageSender.sendMessage(chatId, "Ошибка при добавлении тега: " + e.getMessage());
        }
    }

    private void handleLinkForRemoveTagInput(long chatId, String linkIdStr, DialogData dialogData) {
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
                response.append("ID: ").append(tag.id())
                       .append(", Название: ").append(tag.name()).append("\n");
            }

            dialogData.state(DialogState.WAITING_FOR_TAG_TO_REMOVE);
            dialogData.linkId(linkId);
            dialogRepository.addDialog(chatId, dialogData);

            messageSender.sendMessage(chatId, response.toString());

        } catch (NumberFormatException e) {
            messageSender.sendMessage(chatId, "Неверный формат ID ссылки. Введите числовое значение:");
        } catch (InvalidLinkException | NoResponceException e) {
            log.error("Ошибка при получении тегов для ссылки {}: {}", linkIdStr, e.getMessage());
            dialogRepository.removeDialog(chatId);
            messageSender.sendMessage(chatId, "Ошибка при получении тегов: " + e.getMessage());
        }
    }

    private void handleTagToRemoveInput(long chatId, String tagIdStr, DialogData dialogData) {
        try {
            long tagId = Long.parseLong(tagIdStr);
            long linkId = dialogData.linkId();

            scrapperClient.removeTagFromLink(chatId, linkId, tagId);
            dialogRepository.removeDialog(chatId);
            messageSender.sendMessage(chatId, "Тег успешно удален у ссылки");

        } catch (NumberFormatException e) {
            messageSender.sendMessage(chatId, "Неверный формат ID тега. Введите числовое значение:");
        } catch (TagNotFoundException e) {
            messageSender.sendMessage(chatId, "Тег или ссылка не найдены. Проверьте ID и попробуйте снова.");
            dialogRepository.removeDialog(chatId);
        } catch (InvalidLinkException | NoResponceException e) {
            log.error("Ошибка при удалении тега {} у ссылки {}: {}", tagIdStr, dialogData.linkId(), e.getMessage());
            dialogRepository.removeDialog(chatId);
            messageSender.sendMessage(chatId, "Ошибка при удалении тега: " + e.getMessage());
        }
    }

    private void handleLinkIdInput(long chatId, String linkIdStr, DialogData dialogData) {
        try {
            long linkId = Long.parseLong(linkIdStr);
            List<TagResponse> linkTags = scrapperClient.getTagsForLink(chatId, linkId);

            if (linkTags.isEmpty()) {
                messageSender.sendMessage(chatId, "У этой ссылки нет тегов");
            } else {
                StringBuilder response = new StringBuilder("Теги для ссылки:\n");
                for (TagResponse tag : linkTags) {
                    response.append("ID: ").append(tag.id())
                           .append(", Название: ").append(tag.name()).append("\n");
                }
                messageSender.sendMessage(chatId, response.toString());
            }

            dialogRepository.removeDialog(chatId);

        } catch (NumberFormatException e) {
            messageSender.sendMessage(chatId, "Неверный формат ID ссылки. Введите числовое значение:");
        } catch (InvalidLinkException | NoResponceException e) {
            log.error("Ошибка при получении тегов для ссылки {}: {}", linkIdStr, e.getMessage());
            dialogRepository.removeDialog(chatId);
            messageSender.sendMessage(chatId, "Ошибка при получении тегов: " + e.getMessage());
        }
    }
}
