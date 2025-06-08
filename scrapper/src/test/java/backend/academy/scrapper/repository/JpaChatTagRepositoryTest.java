package backend.academy.scrapper.repository;

import backend.academy.scrapper.ScrapperTestConfiguration;
import org.springframework.context.annotation.Import;
import backend.academy.scrapper.entity.Chat;
import backend.academy.scrapper.entity.ChatTag;
import backend.academy.scrapper.entity.ChatTagId;
import backend.academy.scrapper.entity.Tag;
import backend.academy.scrapper.repository.impl.orm.ChatRepository;
import backend.academy.scrapper.repository.impl.orm.ChatTagRepository;
import backend.academy.scrapper.repository.impl.orm.TagRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.testcontainers.junit.jupiter.Testcontainers;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
@Testcontainers
@Import(ScrapperTestConfiguration.class)
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
class JpaChatTagRepositoryTest {
    @Autowired
    private ChatTagRepository chatTagRepository;

    @Autowired
    private ChatRepository chatRepository;

    @Autowired
    private TagRepository tagRepository;

    private Chat chat1;
    private Chat chat2;
    private Tag tag1;
    private Tag tag2;

    @BeforeEach
    void setUp() {
        chatTagRepository.deleteAll();
        tagRepository.deleteAll();
        chatRepository.deleteAll();

        chat1 = Chat.builder().id(1001L).build();
        chat2 = Chat.builder().id(1002L).build();
        chatRepository.saveAll(List.of(chat1, chat2));

        tag1 = Tag.builder().name("java").build();
        tag2 = Tag.builder().name("spring").build();
        tagRepository.saveAll(List.of(tag1, tag2));
    }

    @Test
    void shouldSaveChatTag() {
        ChatTagId chatTagId = new ChatTagId(chat1.id(), tag1.id());
        ChatTag chatTag = ChatTag.builder()
                .id(chatTagId)
                .chat(chat1)
                .tag(tag1)
                .build();

        ChatTag savedChatTag = chatTagRepository.save(chatTag);

        assertThat(savedChatTag.id()).isEqualTo(chatTagId);
        assertThat(savedChatTag.chat()).isEqualTo(chat1);
        assertThat(savedChatTag.tag()).isEqualTo(tag1);
    }

    @Test
    void shouldFindByChatId() {
        ChatTag chatTag1 = ChatTag.builder()
                .id(new ChatTagId(chat1.id(), tag1.id()))
                .chat(chat1)
                .tag(tag1)
                .build();

        ChatTag chatTag2 = ChatTag.builder()
                .id(new ChatTagId(chat1.id(), tag2.id()))
                .chat(chat1)
                .tag(tag2)
                .build();

        chatTagRepository.saveAll(List.of(chatTag1, chatTag2));

        List<ChatTag> chatTags = chatTagRepository.findByChatId(chat1.id());

        assertThat(chatTags).hasSize(2);
        assertThat(chatTags).extracting(chatTag -> chatTag.tag().name())
                .containsExactlyInAnyOrder("java", "spring");
    }

    @Test
    void shouldFindByTagId() {
        ChatTag chatTag1 = ChatTag.builder()
                .id(new ChatTagId(chat1.id(), tag1.id()))
                .chat(chat1)
                .tag(tag1)
                .build();

        ChatTag chatTag2 = ChatTag.builder()
                .id(new ChatTagId(chat2.id(), tag1.id()))
                .chat(chat2)
                .tag(tag1)
                .build();

        chatTagRepository.saveAll(List.of(chatTag1, chatTag2));

        List<ChatTag> chatTags = chatTagRepository.findByTagId(tag1.id());

        assertThat(chatTags).hasSize(2);
        assertThat(chatTags).extracting(chatTag -> chatTag.chat().id())
                .containsExactlyInAnyOrder(1001L, 1002L);
    }

    @Test
    void shouldFindByChatIdAndTagId() {
        ChatTag chatTag = ChatTag.builder()
                .id(new ChatTagId(chat1.id(), tag1.id()))
                .chat(chat1)
                .tag(tag1)
                .build();
        chatTagRepository.save(chatTag);

        Optional<ChatTag> foundChatTag = chatTagRepository.findByChatIdAndTagId(chat1.id(), tag1.id());

        assertThat(foundChatTag).isPresent();
        assertThat(foundChatTag.get().chat().id()).isEqualTo(chat1.id());
        assertThat(foundChatTag.get().tag().name()).isEqualTo("java");
    }

    @Test
    void shouldReturnEmptyWhenChatTagNotFound() {
        Optional<ChatTag> notFoundChatTag = chatTagRepository.findByChatIdAndTagId(999L, 999L);

        assertThat(notFoundChatTag).isEmpty();
    }

    @Test
    void shouldDeleteByChatIdAndTagId() {
        ChatTagId chatTagId = new ChatTagId(chat1.id(), tag1.id());
        ChatTag chatTag = ChatTag.builder()
                .id(chatTagId)
                .chat(chat1)
                .tag(tag1)
                .build();
        chatTagRepository.save(chatTag);

        chatTagRepository.deleteByChatIdAndTagId(chat1.id(), tag1.id());
        Optional<ChatTag> foundChatTag = chatTagRepository.findById(chatTagId);

        assertThat(foundChatTag).isEmpty();
    }
}
