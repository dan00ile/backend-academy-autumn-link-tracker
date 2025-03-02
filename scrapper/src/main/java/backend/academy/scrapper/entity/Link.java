package backend.academy.scrapper.entity;

import java.util.List;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Setter
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Link {
    private long id;
    private String url;
    private List<String> tags;
    private List<String> filters;
    private String lastUpdated;

    public long id() {
        return this.id;
    }

    public String url() {
        return this.url;
    }

    public List<String> tags() {
        return this.tags;
    }

    public List<String> filters() {
        return this.filters;
    }

    public String lastUpdated() {
        return this.lastUpdated;
    }
}
