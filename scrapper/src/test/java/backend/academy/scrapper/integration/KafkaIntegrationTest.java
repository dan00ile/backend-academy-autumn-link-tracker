package backend.academy.scrapper.integration;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;

import backend.academy.scrapper.dto.LinkUpdate;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.annotation.DirtiesContext;

@SpringBootTest
@DirtiesContext
class KafkaIntegrationTest {

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void shouldCorrectlyMapJsonToLinkUpdateDto() throws Exception {
        String json = """
                {
                    "id": 123,
                    "url": "https://github.com/test/repo",
                    "description": "Test description",
                    "tgChatIds": [456, 789]
                }
                """;

        LinkUpdate linkUpdate = objectMapper.readValue(json, LinkUpdate.class);

        assertNotNull(linkUpdate);
        assertEquals(123L, linkUpdate.id());
        assertEquals("https://github.com/test/repo", linkUpdate.url());
        assertEquals("Test description", linkUpdate.description());
        assertEquals(List.of(456L, 789L), linkUpdate.tgChatIds());
    }

    @Test
    void shouldCorrectlyMapLinkUpdateDtoToJson() throws Exception {
        LinkUpdate linkUpdate = new LinkUpdate(
                123L,
                "https://github.com/test/repo",
                "Test description",
                List.of(456L, 789L)
        );

        String json = objectMapper.writeValueAsString(linkUpdate);

        assertNotNull(json);

        LinkUpdate parsed = objectMapper.readValue(json, LinkUpdate.class);
        assertEquals(linkUpdate.id(), parsed.id());
        assertEquals(linkUpdate.url(), parsed.url());
        assertEquals(linkUpdate.description(), parsed.description());
        assertEquals(linkUpdate.tgChatIds(), parsed.tgChatIds());
    }

    @Test
    void shouldHandleNullDescription() throws Exception {
        String json = """
                {
                    "id": 123,
                    "url": "https://github.com/test/repo",
                    "description": null,
                    "tgChatIds": [456]
                }
                """;

        LinkUpdate linkUpdate = objectMapper.readValue(json, LinkUpdate.class);

        assertNotNull(linkUpdate);
        assertEquals(123L, linkUpdate.id());
        assertEquals("https://github.com/test/repo", linkUpdate.url());
        assertNull(linkUpdate.description());
        assertEquals(List.of(456L), linkUpdate.tgChatIds());
    }
}
