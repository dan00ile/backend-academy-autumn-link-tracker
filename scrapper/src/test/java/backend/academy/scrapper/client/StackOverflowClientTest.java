package backend.academy.scrapper.client;

import static org.junit.jupiter.api.Assertions.*;

import backend.academy.scrapper.exception.InvalidLinkException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class StackOverflowClientTest {
    @InjectMocks
    private StackOverflowClient stackOverflowClient;

    @Test
    void testExtractQuestionId_validUrl() {
        String url = "https://stackoverflow.com/questions/12345678/some-question";
        String expectedId = "12345678";

        String questionId = stackOverflowClient.extractQuestionId(url);

        assertEquals(expectedId, questionId);
    }

    @Test
    void testExtractQuestionId_invalidUrl() {
        String url = "https://stackoverflow.com/questions/invalid-url";

        InvalidLinkException exception = assertThrows(InvalidLinkException.class, () -> {
            stackOverflowClient.extractQuestionId(url);
        });

        assertEquals("Некорректная или неподдерживаемая ссылка", exception.getMessage());
    }
}
