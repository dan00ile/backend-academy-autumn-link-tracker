package backend.academy.bot.controller;

import backend.academy.bot.service.BotService;
import main.java.backend.academy.dto.LinkUpdate;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.ResponseEntity;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class BotControllerTest {
    private final BotService botService = Mockito.mock(BotService.class);
    private final BotController controller = new BotController(botService);

    @Test
    void receiveUpdate_ValidRequest_SendsMessages() {
        LinkUpdate update = new LinkUpdate(1L, "http://example.com", "update", List.of(123L));

        ResponseEntity<?> response = controller.receiveUpdate(update);

        Mockito.verify(botService, Mockito.times(1))
            .sendMessage(123L, "Обновление по ссылке: http://example.com");
        assertEquals(200, response.getStatusCode().value());
    }

    @Test
    void receiveUpdate_InvalidRequest_ReturnsBadRequest() {
        ResponseEntity<?> response1 = controller.receiveUpdate(null);
        ResponseEntity<?> response2 = controller.receiveUpdate(new LinkUpdate(null, null, null, null));

        assertEquals(400, response1.getStatusCode().value());
        assertEquals(400, response2.getStatusCode().value());
    }
}
