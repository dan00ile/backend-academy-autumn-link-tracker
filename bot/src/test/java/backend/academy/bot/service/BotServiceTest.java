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
import backend.academy.bot.repository.DialogRepository;
import backend.academy.bot.utils.DialogState;
import com.pengrad.telegrambot.model.Chat;
import com.pengrad.telegrambot.model.Message;
import com.pengrad.telegrambot.model.Update;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class BotServiceTest {
    @Mock
    private DialogRepository dialogRepository;

    @Mock
    private CommandHandler commandHandler;

    @Mock
    private DialogHandler dialogHandler;

    @InjectMocks
    private BotService botService;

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

        verify(dialogHandler, times(1)).handleDialog(123L, "/track", dialogData);
    }
}
