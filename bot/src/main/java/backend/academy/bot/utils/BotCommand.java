package backend.academy.bot.utils;

import lombok.Getter;

@Getter
public enum BotCommand {
    START("/start", "Начать работу в боте"),
    HELP("/help", "Показать список команд"),
    TRACK("/track", "Добавить ссылку для отслеживания"),
    UNTRACK("/untrack", "Удалить ссылку из отслеживания"),
    LIST("/list", "Показать список отслеживаемых ссылок");

    private final String command;
    private final String description;

    BotCommand(String command, String description) {
        this.command = command;
        this.description = description;
    }

    public static BotCommand fromString(String text) {
        for (BotCommand cmd : BotCommand.values()) {
            if (cmd.command.equalsIgnoreCase(text.trim())) {
                return cmd;
            }
        }
        return null;
    }
}
