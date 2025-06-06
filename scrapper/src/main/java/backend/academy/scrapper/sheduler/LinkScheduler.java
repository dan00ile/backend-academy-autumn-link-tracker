package backend.academy.scrapper.sheduler;

import backend.academy.scrapper.dto.Change;
import backend.academy.scrapper.entity.Link;
import java.time.LocalDateTime;
import java.util.List;

public interface LinkScheduler {
    void checkLink(Link link);
    
    List<? extends Change> getChanges(String url, LocalDateTime since);
    
    boolean supports(String url);
} 