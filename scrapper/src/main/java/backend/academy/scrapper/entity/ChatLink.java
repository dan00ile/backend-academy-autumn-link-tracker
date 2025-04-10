package backend.academy.scrapper.entity;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.IdClass;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.JoinTable;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import java.util.List;

@Entity
@Table(name = "chat_links")
@IdClass(ChatLinkId.class)
@Getter
@Setter
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ChatLink {
    @Id
    @ManyToOne
    @JoinColumn(name = "chat_id")
    @EqualsAndHashCode.Include
    private Chat chat;

    @Id
    @ManyToOne
    @JoinColumn(name = "link_id")
    @EqualsAndHashCode.Include
    private LinkEntity link;

    @ManyToMany
    @JoinTable(
        name = "chat_link_filters",
        joinColumns = {
            @JoinColumn(name = "chat_id", referencedColumnName = "chat_id"),
            @JoinColumn(name = "link_id", referencedColumnName = "link_id")
        },
        inverseJoinColumns = @JoinColumn(name = "filter_id")
    )
    private List<Filter> filters;

    @ManyToMany
    @JoinTable(
        name = "chat_link_tags",
        joinColumns = {
            @JoinColumn(name = "chat_id", referencedColumnName = "chat_id"),
            @JoinColumn(name = "link_id", referencedColumnName = "link_id")
        },
        inverseJoinColumns = @JoinColumn(name = "tag_id")
    )
    private List<Tag> tags;
}
