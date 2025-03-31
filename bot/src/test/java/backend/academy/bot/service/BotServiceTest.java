package backend.academy.bot.service;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import backend.academy.bot.dto.DialogData;
import backend.academy.bot.handler.BotUpdateListener;
import backend.academy.bot.repository.DialogRepository;
import backend.academy.bot.utils.BotCommand;
import backend.academy.bot.utils.DialogState;
import com.pengrad.telegrambot.TelegramBot;
import com.pengrad.telegrambot.model.Chat;
import com.pengrad.telegrambot.model.Message;
import com.pengrad.telegrambot.model.Update;
import com.pengrad.telegrambot.request.SendMessage;
import java.util.List;
import java.util.Optional;
import com.pengrad.telegrambot.request.SetMyCommands;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Captor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class BotServiceTest {
    @Mock
    private TelegramBot bot;
    @Mock
    private DialogRepository dialogRepository;
    @Mock
    private CommandHandler commandHandler;
    @Mock
    private DialogHandler dialogHandler;
    @InjectMocks
    private BotService botService;
    @Captor
    private ArgumentCaptor<SendMessage> sendMessageCaptor;

    @Test
    void testHandleUpdate_withNullMessage() {
        Update update = mock(Update.class);
        when(update.message()).thenReturn(null);

        botService.handleUpdate(update);

        verify(commandHandler, never()).handleCommand(anyLong(), anyString());
        verify(dialogHandler, never()).handleDialog(anyLong(), anyString(), any());
    }


    @Test
    void testHandleUpdate_withStartCommand() {
        Update update = mock(Update.class);
        Message message = mock(Message.class);
        Chat chat = mock(Chat.class);
        when(update.message()).thenReturn(message);
        when(message.text()).thenReturn("/start");
        when(message.chat()).thenReturn(chat);
        when(chat.id()).thenReturn(123L);

        when(dialogRepository.findByChatId(123L)).thenReturn(Optional.empty());

        botService.handleUpdate(update);

        verify(commandHandler, times(1)).handleCommand(123L, "/start");
    }

    @Test
    void testHandleUpdate_withTrackedLink() {
        Update update = mock(Update.class);
        Message message = mock(Message.class);
        Chat chat = mock(Chat.class);
        when(update.message()).thenReturn(message);
        when(message.text()).thenReturn("/track");
        when(message.chat()).thenReturn(chat);
        when(chat.id()).thenReturn(123L);

        DialogData dialogData = new DialogData();
        dialogData.state(DialogState.WAITING_FOR_TRACK_LINK);
        when(dialogRepository.findByChatId(123L)).thenReturn(Optional.of(dialogData));

        botService.handleUpdate(update);

        verify(dialogHandler, times(1))
            .handleDialog(123L, "/track", dialogData);
    }

    @Test
    void testSendMessage() {
        long chatId = 123L;
        String text = "Test message";

        botService.sendMessage(chatId, text);

        verify(bot).execute(sendMessageCaptor.capture());

        SendMessage actual = sendMessageCaptor.getValue();
        Assertions.assertEquals(chatId, actual.getParameters().get("chat_id"));
        Assertions.assertEquals(text, actual.getParameters().get("text"));
    }

    @Test
    void testSendMessages() {
        long chatId1 = 123L;
        long chatId2 = 456L;
        String text = "Test message";

        botService.sendMessages(List.of(chatId1, chatId2), text);

        verify(bot, times(2)).execute(sendMessageCaptor.capture());

        List<SendMessage> sentMessages = sendMessageCaptor.getAllValues();

        Assertions.assertEquals(chatId1, sentMessages.get(0).getParameters().get("chat_id"));
        Assertions.assertEquals(text, sentMessages.get(0).getParameters().get("text"));

        Assertions.assertEquals(chatId2, sentMessages.get(1).getParameters().get("chat_id"));
        Assertions.assertEquals(text, sentMessages.get(1).getParameters().get("text"));
    }
}
