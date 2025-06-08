package backend.academy.scrapper.service;

import backend.academy.scrapper.repository.LinkRepository;
import backend.academy.scrapper.service.impl.SqlChatService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class SqlChatServiceTest {

    @Mock
    private LinkRepository linkRepository;

    private SqlChatService chatService;

    @BeforeEach
    void setUp() {
        chatService = new SqlChatService(linkRepository);
    }

    @Test
    void addChat_ShouldCallRepository() {
        long chatId = 12345L;

        chatService.addChat(chatId);

        verify(linkRepository, times(1)).addChat(chatId);
    }

    @Test
    void removeChat_ShouldCallRepository() {
        long chatId = 12345L;

        chatService.removeChat(chatId);

        verify(linkRepository, times(1)).removeChat(chatId);
    }

    @Test
    void chatExists_ShouldReturnTrue_WhenRepositoryReturnsTrue() {
        long chatId = 12345L;
        when(linkRepository.chatExists(chatId)).thenReturn(true);

        boolean result = chatService.chatExists(chatId);

        assertThat(result).isTrue();
        verify(linkRepository, times(1)).chatExists(chatId);
    }

    @Test
    void chatExists_ShouldReturnFalse_WhenRepositoryReturnsFalse() {
        long chatId = 12345L;
        when(linkRepository.chatExists(chatId)).thenReturn(false);

        boolean result = chatService.chatExists(chatId);

        assertThat(result).isFalse();
        verify(linkRepository, times(1)).chatExists(chatId);
    }
} 