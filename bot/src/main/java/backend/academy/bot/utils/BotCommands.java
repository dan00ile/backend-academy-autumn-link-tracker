package backend.academy.bot.utils;

import lombok.Getter;

@Getter
public enum BotCommands {
    START("/start", "Начать работу в боте"),
    HELP("/help", "Показать список команд"),
    TRACK("/track", "Добавить ссылку для отслеживания"),
    UNTRACK("/untrack", "Удалить ссылку из отслеживания"),
    LIST("/list", "Показать список отслеживаемых ссылок"),
    CREATE_TAG("/createtag", "Создать новый тег"),
    LIST_TAGS("/listtags", "Показать список тегов"),
    ADD_TAG("/addtag", "Добавить тег к ссылке"),
    REMOVE_TAG("/removetag", "Удалить тег у ссылки"),
    TAGS_FOR_LINK("/tagsforlink", "Показать теги для ссылки");

    private final String command;
    private final String description;

    BotCommands(String command, String description) {
        this.command = command;
        this.description = description;
    }

    public static BotCommands fromString(String text) {
        if (text == null) {
            return null;
        }
        for (BotCommands cmd : values()) {
            if (cmd.command.equalsIgnoreCase(text.trim())) {
                return cmd;
            }
        }
        return null;
    }
}
