package backend.academy.scrapper.entity;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import java.util.HashSet;
import java.util.Set;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "chats")
@Getter
@Setter
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Chat {
    @Id
    @EqualsAndHashCode.Include
    private Long id;

    @OneToMany(mappedBy = "chat")
    private Set<ChatLink> chatLinks = new HashSet<>();

    @OneToMany(mappedBy = "chat")
    private Set<ChatTag> chatTags = new HashSet<>();
}
