package backend.academy.bot.service;

import static org.mockito.Mockito.*;

import com.pengrad.telegrambot.TelegramBot;
import com.pengrad.telegrambot.request.SendMessage;
import java.util.Arrays;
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

    @Test
    void testSendMessages_ShouldInvokeSendMessageCorrectNumberOfTimes() {
        List<Long> chatIds = Arrays.asList(123L, 456L, 789L);
        String text = "Test message";

        messageSender.sendMessages(chatIds, text);

        verify(bot, times(3)).execute(any(SendMessage.class));
    }
}
