package backend.academy.scrapper.model;

import java.util.List;
import java.util.Objects;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Link {
    private long id;
    private String url;
    private List<String> tags;
    private List<String> filters;
    private String lastUpdated;

    public boolean equals(@org.jspecify.annotations.Nullable final Object o) {
        if (o == this) return true;
        if (!(o instanceof Link)) return false;
        final Link other = (Link) o;
        if (!other.canEqual((Object) this)) return false;
        return true;
    }

    protected boolean canEqual(@org.jspecify.annotations.Nullable final Object other) {
        return other instanceof Link;
    }

    @Override
    public int hashCode() {
        return Objects.hashCode(url);
    }
}
