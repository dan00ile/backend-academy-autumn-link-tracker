package backend.academy.scrapper.repository;

import backend.academy.scrapper.ScrapperTestConfiguration;
import backend.academy.scrapper.entity.Chat;
import backend.academy.scrapper.entity.ChatLink;
import backend.academy.scrapper.entity.ChatLinkId;
import backend.academy.scrapper.entity.Link;
import backend.academy.scrapper.repository.impl.orm.ChatLinkRepository;
import backend.academy.scrapper.repository.impl.orm.ChatRepository;
import backend.academy.scrapper.repository.impl.orm.LinkRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.context.annotation.Import;
import org.testcontainers.junit.jupiter.Testcontainers;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
@Testcontainers
@Import(ScrapperTestConfiguration.class)
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
class JpaChatLinkRepositoryTest {

    @Autowired
    private ChatLinkRepository chatLinkRepository;

    @Autowired
    private ChatRepository chatRepository;

    @Autowired
    private LinkRepository linkRepository;

    private Chat chat1;
    private Chat chat2;
    private Link link1;
    private Link link2;

    @BeforeEach
    void setUp() {
        chatLinkRepository.deleteAll();
        linkRepository.deleteAll();
        chatRepository.deleteAll();

        chat1 = Chat.builder().id(1001L).build();
        chat2 = Chat.builder().id(1002L).build();
        chatRepository.saveAll(List.of(chat1, chat2));

        link1 = Link.builder()
                .url("https://test1.com")
                .lastUpdated(LocalDateTime.now())
                .build();
        link2 = Link.builder()
                .url("https://test2.com")
                .lastUpdated(LocalDateTime.now())
                .build();
        linkRepository.saveAll(List.of(link1, link2));
    }

    @Test
    void shouldSaveChatLink() {
        ChatLinkId chatLinkId = new ChatLinkId(chat1.id(), link1.id());
        ChatLink chatLink = ChatLink.builder()
                .id(chatLinkId)
                .chat(chat1)
                .link(link1)
                .build();

        ChatLink savedChatLink = chatLinkRepository.save(chatLink);

        assertThat(savedChatLink.id()).isEqualTo(chatLinkId);
        assertThat(savedChatLink.chat()).isEqualTo(chat1);
        assertThat(savedChatLink.link()).isEqualTo(link1);
    }

    @Test
    void shouldFindByChatId() {
        ChatLink chatLink1 = ChatLink.builder()
                .id(new ChatLinkId(chat1.id(), link1.id()))
                .chat(chat1)
                .link(link1)
                .build();

        ChatLink chatLink2 = ChatLink.builder()
                .id(new ChatLinkId(chat1.id(), link2.id()))
                .chat(chat1)
                .link(link2)
                .build();

        chatLinkRepository.saveAll(List.of(chatLink1, chatLink2));

        List<ChatLink> chatLinks = chatLinkRepository.findByChatId(chat1.id());

        assertThat(chatLinks).hasSize(2);
        assertThat(chatLinks).extracting(chatLink -> chatLink.link().url())
                .containsExactlyInAnyOrder("https://test1.com", "https://test2.com");
    }

    @Test
    void shouldFindByLinkId() {
        ChatLink chatLink1 = ChatLink.builder()
                .id(new ChatLinkId(chat1.id(), link1.id()))
                .chat(chat1)
                .link(link1)
                .build();

        ChatLink chatLink2 = ChatLink.builder()
                .id(new ChatLinkId(chat2.id(), link1.id()))
                .chat(chat2)
                .link(link1)
                .build();

        chatLinkRepository.saveAll(List.of(chatLink1, chatLink2));

        List<ChatLink> chatLinks = chatLinkRepository.findByLinkId(link1.id());

        assertThat(chatLinks).hasSize(2);
        assertThat(chatLinks).extracting(chatLink -> chatLink.chat().id())
                .containsExactlyInAnyOrder(1001L, 1002L);
    }

    @Test
    void shouldFindByChatIdAndLinkId() {
        ChatLink chatLink = ChatLink.builder()
                .id(new ChatLinkId(chat1.id(), link1.id()))
                .chat(chat1)
                .link(link1)
                .build();
        chatLinkRepository.save(chatLink);

        Optional<ChatLink> foundChatLink = chatLinkRepository.findByChatIdAndLinkId(chat1.id(), link1.id());

        assertThat(foundChatLink).isPresent();
        assertThat(foundChatLink.get().chat().id()).isEqualTo(chat1.id());
        assertThat(foundChatLink.get().link().url()).isEqualTo("https://test1.com");
    }

    @Test
    void shouldReturnEmptyWhenChatLinkNotFound() {
        Optional<ChatLink> notFoundChatLink = chatLinkRepository.findByChatIdAndLinkId(999L, 999L);

        assertThat(notFoundChatLink).isEmpty();
    }

    @Test
    void shouldDeleteChatLink() {
        ChatLinkId chatLinkId = new ChatLinkId(chat1.id(), link1.id());
        ChatLink chatLink = ChatLink.builder()
                .id(chatLinkId)
                .chat(chat1)
                .link(link1)
                .build();
        chatLinkRepository.save(chatLink);

        chatLinkRepository.deleteById(chatLinkId);
        Optional<ChatLink> foundChatLink = chatLinkRepository.findById(chatLinkId);

        assertThat(foundChatLink).isEmpty();
    }
}
