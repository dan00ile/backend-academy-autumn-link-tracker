package backend.academy.scrapper.repository;

import backend.academy.scrapper.ScrapperTestConfiguration;
import org.springframework.context.annotation.Import;
import backend.academy.scrapper.entity.Chat;
import backend.academy.scrapper.repository.impl.orm.ChatRepository;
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
class JpaChatRepositoryTest {
    @Autowired
    private ChatRepository chatRepository;

    @Test
    void shouldSaveChat() {
        Long chatId = 123456789L;
        Chat chat = Chat.builder()
            .id(chatId)
            .build();


        Chat savedChat = chatRepository.save(chat);


        assertThat(savedChat.id()).isEqualTo(chatId);
    }

    @Test
    void shouldFindChatById() {
        Long chatId = 987654321L;
        Chat chat = Chat.builder()
            .id(chatId)
            .build();
        chatRepository.save(chat);


        Optional<Chat> foundChat = chatRepository.findById(chatId);


        assertThat(foundChat).isPresent();
        assertThat(foundChat.get().id()).isEqualTo(chatId);
    }

    @Test
    void shouldReturnEmptyWhenChatNotFound() {
        Optional<Chat> notFoundChat = chatRepository.findById(111222333L);


        assertThat(notFoundChat).isEmpty();
    }

    @Test
    void shouldFindAllChats() {
        chatRepository.deleteAll();

        Chat chat1 = Chat.builder().id(111L).build();
        Chat chat2 = Chat.builder().id(222L).build();
        Chat chat3 = Chat.builder().id(333L).build();

        chatRepository.saveAll(List.of(chat1, chat2, chat3));


        List<Chat> allChats = chatRepository.findAll();


        assertThat(allChats).hasSize(3);
        assertThat(allChats).extracting(Chat::id)
            .containsExactlyInAnyOrder(111L, 222L, 333L);
    }

    @Test
    void shouldDeleteChat() {
        Long chatId = 555L;
        Chat chat = Chat.builder()
            .id(chatId)
            .build();
        chatRepository.save(chat);


        chatRepository.deleteById(chatId);
        Optional<Chat> foundChat = chatRepository.findById(chatId);


        assertThat(foundChat).isEmpty();
    }
}
