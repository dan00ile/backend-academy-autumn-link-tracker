package backend.academy.scrapper.dto.stackOverflow;

import backend.academy.scrapper.dto.Change;
import java.time.LocalDateTime;

public record StackOverflowChange(
    String type,
    String questionTitle,
    String username,
    LocalDateTime creationTime,
    String preview
) implements Change {
    
    @Override
    public String getType() {
        return type;
    }
    
    @Override
    public String getTitle() {
        return questionTitle;
    }
    
    @Override
    public String getUsername() {
        return username;
    }
    
    @Override
    public LocalDateTime getCreationTime() {
        return creationTime;
    }
    
    @Override
    public String getPreview() {
        return preview;
    }
    
    @Override
    public String getDescription() {
        return String.format(
            "Новый %s для вопроса \"%s\":\n" +
                "Пользователь: %s\n" +
                "Время создания: %s\n" +
                "Превью: %s",
            type,
            questionTitle,
            username,
            creationTime.toString(),
            preview
        );
    }
}
