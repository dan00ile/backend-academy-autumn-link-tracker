package backend.academy.scrapper.dto.github;

import backend.academy.scrapper.dto.Change;
import java.time.LocalDateTime;

public record GitHubChange(
    String type,
    String title,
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
        return title;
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
            "Новый %s: \"%s\"\n" +
                "Пользователь: %s\n" +
                "Время создания: %s\n" +
                "Превью: %s",
            type,
            title,
            username,
            creationTime.toString(),
            preview
        );
    }
}
