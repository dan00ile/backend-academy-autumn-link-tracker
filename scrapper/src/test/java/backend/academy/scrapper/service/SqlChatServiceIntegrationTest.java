package backend.academy.scrapper.service;

import backend.academy.scrapper.BaseSqlIntegrationTest;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

import static org.assertj.core.api.Assertions.assertThat;

class SqlChatServiceIntegrationTest extends BaseSqlIntegrationTest {

    @Autowired
    private ChatService chatService;

    @Test
    void addChat_IntegrationTest() {
        long chatId = 12345L;

        chatService.addChat(chatId);

        Integer count = jdbcTemplate.queryForObject(
            "SELECT COUNT(*) FROM chats WHERE id = ?",
            Integer.class,
            chatId
        );
        assertThat(count).isEqualTo(1);
    }

    @Test
    void addChat_ShouldNotDuplicateExistingChat_IntegrationTest() {
        long chatId = 12345L;
        chatService.addChat(chatId);

        chatService.addChat(chatId);

        Integer count = jdbcTemplate.queryForObject(
            "SELECT COUNT(*) FROM chats WHERE id = ?",
            Integer.class,
            chatId
        );
        assertThat(count).isEqualTo(1);
    }

    @Test
    void removeChat_IntegrationTest() {
        long chatId = 12345L;
        chatService.addChat(chatId);

        chatService.removeChat(chatId);

        Integer count = jdbcTemplate.queryForObject(
            "SELECT COUNT(*) FROM chats WHERE id = ?",
            Integer.class,
            chatId
        );
        assertThat(count).isEqualTo(0);
    }

    @Test
    void chatExists_ShouldReturnTrue_WhenChatExists_IntegrationTest() {
        long chatId = 12345L;
        chatService.addChat(chatId);

        boolean exists = chatService.chatExists(chatId);

        assertThat(exists).isTrue();
    }

    @Test
    void chatExists_ShouldReturnFalse_WhenChatDoesNotExist_IntegrationTest() {
        long nonExistentChatId = 99999L;

        boolean exists = chatService.chatExists(nonExistentChatId);

        assertThat(exists).isFalse();
    }
} 