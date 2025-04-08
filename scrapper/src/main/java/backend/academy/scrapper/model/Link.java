package backend.academy.scrapper.model;

import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.List;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
public class Link {
    private long id;

    @EqualsAndHashCode.Include
    private String url;

    private List<String> tags;
    private List<String> filters;
    private LocalDateTime lastUpdated;
}
