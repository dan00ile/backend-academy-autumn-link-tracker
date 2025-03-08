package backend.academy.bot.service;

import backend.academy.bot.BotConfig;
import backend.academy.bot.client.ScrapperClient;
import backend.academy.bot.dto.LinkResponse;
import backend.academy.bot.dto.ListLinksResponse;
import com.pengrad.telegrambot.TelegramBot;
import com.pengrad.telegrambot.request.SendMessage;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class BotServiceTest {

    @Mock
    private ScrapperClient scrapperClient;

    @Mock
    private TelegramBot telegramBot;

    private BotService botService;

    @BeforeEach
    void setUp() {
        botService = new BotService(scrapperClient, telegramBot);
    }

    @Test
    void testListCommand_ShouldReturnFormattedList_WhenLinksExist() {
        long chatId = 123L;
        List<LinkResponse> links = Arrays.asList(
            new LinkResponse(1L, "https://example1.com", Arrays.asList("tag1", "tag2"), List.of("filter1")),
            new LinkResponse(2L, "https://example2.com", Collections.emptyList(), Collections.emptyList())
        );
        when(scrapperClient.getLinks(chatId)).thenReturn(new ListLinksResponse(links, 2));

        botService.handleCommand(chatId, "/list");


        ArgumentCaptor<SendMessage> captor = ArgumentCaptor.forClass(SendMessage.class);
        verify(telegramBot, times(1)).execute(captor.capture());

        String expectedMessage =
            "Ваши ссылки:\n" +
                "https://example1.com\n" +
                "Теги: tag1, tag2\n" +
                "Фильтры: filter1\n\n" +
                "https://example2.com\n" +
                "Теги: \n" +
                "Фильтры: \n\n";

        assertEquals(expectedMessage, captor.getValue().getParameters().get("text"));
    }

    @Test
    void testHandleUnknownCommand_ShouldRespondWithErrorMessage() {
        long chatId = 123L;
        String unknownCommand = "/unknown";

        botService.handleCommand(chatId, unknownCommand);

        ArgumentCaptor<SendMessage> captor = ArgumentCaptor.forClass(SendMessage.class);
        verify(telegramBot, times(1)).execute(captor.capture());

        assertEquals("Неизвестная команда. Введите /help для списка команд.", captor.getValue().getParameters().get("text"));
    }
}
