package backend.academy.bot.controller;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;

import backend.academy.bot.dto.LinkUpdate;
import backend.academy.bot.service.BotService;
import java.util.Collections;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

@ExtendWith(MockitoExtension.class)
class BotControllerTest {
    @Mock
    private BotService botService;

    @InjectMocks
    private BotController controller;

    @Test
    void receiveUpdate_ValidRequest_SendsMessages() {
        LinkUpdate update = new LinkUpdate(1L, "http://example.com", "Описание обновления", "testuser", List.of(123L));

        ResponseEntity<?> response = controller.receiveUpdate(update);

        verify(botService, times(1))
                .sendMessages(
                        List.of(123L),
                        "Обновление по ссылке: http://example.com\n\nОписание обновления\n\nАвтор: testuser");
        assertEquals(HttpStatus.OK, response.getStatusCode());
    }

    @Test
    void receiveUpdate_InvalidRequest_ReturnsBadRequest() {
        ResponseEntity<?> response = controller.receiveUpdate(null);

        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        verifyNoInteractions(botService);
    }

    @Test
    void receiveUpdate_MultipleChatIds_SendsToAllChats() {
        List<Long> chatIds = List.of(123L, 456L, 789L);
        LinkUpdate update = new LinkUpdate(2L, "https://github.com/user/repo", "Новый коммит", "testuser", chatIds);

        ResponseEntity<?> response = controller.receiveUpdate(update);

        verify(botService, times(1))
                .sendMessages(
                        chatIds,
                        "Обновление по ссылке: https://github.com/user/repo\n\nНовый коммит\n\nАвтор: testuser");
        assertEquals(HttpStatus.OK, response.getStatusCode());
    }

    @Test
    void receiveUpdate_EmptyChatIdsList_SendsMessages() {
        LinkUpdate update = new LinkUpdate(3L, "http://test.com", "Тест", "testuser", Collections.emptyList());

        ResponseEntity<?> response = controller.receiveUpdate(update);

        verify(botService, times(1))
                .sendMessages(
                        Collections.emptyList(), "Обновление по ссылке: http://test.com\n\nТест\n\nАвтор: testuser");
        assertEquals(HttpStatus.OK, response.getStatusCode());
    }

    @Test
    void receiveUpdate_NullDescription_HandlesGracefully() {
        LinkUpdate update = new LinkUpdate(4L, "http://example.com", null, "testuser", List.of(123L));

        ResponseEntity<?> response = controller.receiveUpdate(update);

        verify(botService, times(1))
                .sendMessages(List.of(123L), "Обновление по ссылке: http://example.com\n\nnull\n\nАвтор: testuser");
        assertEquals(HttpStatus.OK, response.getStatusCode());
    }

    @Test
    void receiveUpdate_EmptyDescription_HandlesGracefully() {
        LinkUpdate update = new LinkUpdate(5L, "http://example.com", "", "testuser", List.of(456L));

        ResponseEntity<?> response = controller.receiveUpdate(update);

        verify(botService, times(1))
                .sendMessages(List.of(456L), "Обновление по ссылке: http://example.com\n\n\n\nАвтор: testuser");
        assertEquals(HttpStatus.OK, response.getStatusCode());
    }

    @Test
    void receiveUpdate_LongUrl_HandlesCorrectly() {
        String longUrl =
                "https://very-long-domain-name.com/path/to/resource/with/many/segments/and/parameters?param1=value1&param2=value2";
        LinkUpdate update = new LinkUpdate(6L, longUrl, "Длинная ссылка", "testuser", List.of(789L));

        ResponseEntity<?> response = controller.receiveUpdate(update);

        verify(botService, times(1))
                .sendMessages(
                        List.of(789L), "Обновление по ссылке: " + longUrl + "\n\nДлинная ссылка\n\nАвтор: testuser");
        assertEquals(HttpStatus.OK, response.getStatusCode());
    }

    @Test
    void receiveUpdate_SpecialCharactersInDescription_HandlesCorrectly() {
        LinkUpdate update = new LinkUpdate(
                7L, "http://example.com", "Описание с эмодзи 🚀 и спец. символами @#$%", "testuser", List.of(111L));

        ResponseEntity<?> response = controller.receiveUpdate(update);

        verify(botService, times(1))
                .sendMessages(
                        List.of(111L),
                        "Обновление по ссылке: http://example.com\n\nОписание с эмодзи 🚀 и спец. символами @#$%\n\nАвтор: testuser");
        assertEquals(HttpStatus.OK, response.getStatusCode());
    }

    @Test
    void receiveUpdate_SingleChatId_Works() {
        LinkUpdate update = new LinkUpdate(8L, "http://single.com", "Одиночный чат", "testuser", List.of(999L));

        ResponseEntity<?> response = controller.receiveUpdate(update);

        verify(botService, times(1))
                .sendMessages(
                        List.of(999L), "Обновление по ссылке: http://single.com\n\nОдиночный чат\n\nАвтор: testuser");
        assertEquals(HttpStatus.OK, response.getStatusCode());
    }

    @Test
    void receiveUpdate_NullAuthor_DoesNotIncludeAuthor() {
        LinkUpdate update = new LinkUpdate(9L, "http://example.com", "Тест без автора", null, List.of(123L));

        ResponseEntity<?> response = controller.receiveUpdate(update);

        verify(botService, times(1))
                .sendMessages(List.of(123L), "Обновление по ссылке: http://example.com\n\nТест без автора");
        assertEquals(HttpStatus.OK, response.getStatusCode());
    }

    @Test
    void receiveUpdate_EmptyAuthor_DoesNotIncludeAuthor() {
        LinkUpdate update = new LinkUpdate(10L, "http://example.com", "Тест с пустым автором", "", List.of(123L));

        ResponseEntity<?> response = controller.receiveUpdate(update);

        verify(botService, times(1))
                .sendMessages(List.of(123L), "Обновление по ссылке: http://example.com\n\nТест с пустым автором");
        assertEquals(HttpStatus.OK, response.getStatusCode());
    }
}
