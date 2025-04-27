package backend.academy.scrapper.dto;

import lombok.AllArgsConstructor;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.Setter;
import java.time.LocalDateTime;
import java.util.List;

@Getter
@Setter
@AllArgsConstructor
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
public class LinkDTO {
    @EqualsAndHashCode.Include
    private String url;

    private List<String> tags;
    private List<String> filters;
    private LocalDateTime lastUpdated;
}
