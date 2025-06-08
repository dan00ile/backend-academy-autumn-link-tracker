package backend.academy.bot.service;

import static org.mockito.Mockito.*;
import static org.junit.jupiter.api.Assertions.*;

import com.pengrad.telegrambot.TelegramBot;
import com.pengrad.telegrambot.request.SendMessage;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class MessageSenderTest {
    @Mock
    private TelegramBot bot;

    @InjectMocks
    private MessageSender messageSender;

    @Captor
    private ArgumentCaptor<SendMessage> sendMessageCaptor;

    @Test
    void testSendMessages_ShouldInvokeSendMessageCorrectNumberOfTimes() {
        List<Long> chatIds = Arrays.asList(123L, 456L, 789L);
        String text = "Тестовое сообщение";

        messageSender.sendMessages(chatIds, text);

        verify(bot, times(3)).execute(any(SendMessage.class));
    }

    @Test
    void testSendMessage_SingleChat() {
        long chatId = 123L;
        String text = "Одиночное сообщение";

        messageSender.sendMessage(chatId, text);

        verify(bot, times(1)).execute(sendMessageCaptor.capture());
        SendMessage capturedMessage = sendMessageCaptor.getValue();
        assertEquals(chatId, (long) capturedMessage.getParameters().get("chat_id"));
        assertEquals(text, capturedMessage.getParameters().get("text"));
    }

    @Test
    void testSendMessages_EmptyList() {
        List<Long> chatIds = Collections.emptyList();
        String text = "Сообщение для пустого списка";

        messageSender.sendMessages(chatIds, text);

        verify(bot, never()).execute(any(SendMessage.class));
    }

    @Test
    void testSendMessages_SingleChatInList() {
        List<Long> chatIds = List.of(456L);
        String text = "Сообщение для одного чата";

        messageSender.sendMessages(chatIds, text);

        verify(bot, times(1)).execute(sendMessageCaptor.capture());
        SendMessage capturedMessage = sendMessageCaptor.getValue();
        assertEquals(456L, (long) capturedMessage.getParameters().get("chat_id"));
        assertEquals(text, capturedMessage.getParameters().get("text"));
    }

    @Test
    void testSendMessages_NullList() {
        List<Long> chatIds = null;
        String text = "Сообщение для null списка";

        assertThrows(NullPointerException.class, () -> {
            messageSender.sendMessages(chatIds, text);
        });
    }

    @Test
    void testSendMessage_NullText() {
        long chatId = 123L;
        String text = null;

        messageSender.sendMessage(chatId, text);

        verify(bot, times(1)).execute(sendMessageCaptor.capture());
        SendMessage capturedMessage = sendMessageCaptor.getValue();
        assertEquals(chatId, (long) capturedMessage.getParameters().get("chat_id"));
        assertNull(capturedMessage.getParameters().get("text"));
    }

    @Test
    void testSendMessage_EmptyText() {
        long chatId = 789L;
        String text = "";

        messageSender.sendMessage(chatId, text);

        verify(bot, times(1)).execute(sendMessageCaptor.capture());
        SendMessage capturedMessage = sendMessageCaptor.getValue();
        assertEquals(chatId, (long) capturedMessage.getParameters().get("chat_id"));
        assertEquals("", capturedMessage.getParameters().get("text"));
    }

    @Test
    void testSendMessages_LargeList() {
        List<Long> chatIds = Arrays.asList(1L, 2L, 3L, 4L, 5L, 6L, 7L, 8L, 9L, 10L);
        String text = "Массовая рассылка";

        messageSender.sendMessages(chatIds, text);

        verify(bot, times(10)).execute(any(SendMessage.class));
    }

    @Test
    void testSendMessages_DuplicateChatIds() {
        List<Long> chatIds = Arrays.asList(123L, 123L, 456L, 123L);
        String text = "Сообщение с дубликатами";

        messageSender.sendMessages(chatIds, text);

        verify(bot, times(4)).execute(any(SendMessage.class));
    }
}
