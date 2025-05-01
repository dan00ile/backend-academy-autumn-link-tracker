package backend.academy.scrapper.entity;

import jakarta.persistence.EmbeddedId;
import jakarta.persistence.Entity;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.JoinTable;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.MapsId;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import java.util.HashSet;
import java.util.Set;

@Entity
@Table(name = "chat_links")
@Getter
@Setter
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ChatLink {
    @EmbeddedId
    @EqualsAndHashCode.Include
    private ChatLinkId id;

    @ManyToOne
    @MapsId("chatId")
    @JoinColumn(name = "chat_id", insertable = false, updatable = false)
    private Chat chat;

    @ManyToOne
    @MapsId("linkId")
    @JoinColumn(name = "link_id", insertable = false, updatable = false)
    private Link link;

    @ManyToMany
    @JoinTable(
        name = "chat_link_filters",
        joinColumns = {
            @JoinColumn(name = "chat_id", referencedColumnName = "chat_id"),
            @JoinColumn(name = "link_id", referencedColumnName = "link_id")
        },
        inverseJoinColumns = @JoinColumn(name = "filter_id")
    )
    private Set<Filter> filters = new HashSet<>();

    @ManyToMany
    @JoinTable(
        name = "chat_link_tags",
        joinColumns = {
            @JoinColumn(name = "chat_id", referencedColumnName = "chat_id"),
            @JoinColumn(name = "link_id", referencedColumnName = "link_id")
        },
        inverseJoinColumns = @JoinColumn(name = "tag_id")
    )
    private Set<Tag> tags = new HashSet<>();
}
