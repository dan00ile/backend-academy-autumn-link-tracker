package backend.academy.scrapper.controller;

import backend.academy.scrapper.BaseIntegrationTest;
import backend.academy.scrapper.dto.AddLinkRequest;
import backend.academy.scrapper.dto.LinkResponse;
import backend.academy.scrapper.dto.ListLinksResponse;
import backend.academy.scrapper.dto.RemoveLinkRequest;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@Import(backend.academy.scrapper.config.ModernMockedClientsTestConfiguration.class)
class ScrapperControllerTest extends BaseIntegrationTest {
    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    private final long testChatId = 12345L;

    @Test
    void shouldRegisterChat() throws Exception {
        mockMvc.perform(post("/scrapper/api/v1/tg-chat/{id}", testChatId))
            .andExpect(status().isOk());

        MvcResult result = mockMvc.perform(get("/scrapper/api/v1/links")
                .header("Tg-Chat-Id", testChatId))
            .andExpect(status().isOk())
            .andReturn();

        ListLinksResponse response = objectMapper.readValue(
            result.getResponse().getContentAsString(),
            ListLinksResponse.class
        );

        assertThat(response).isNotNull();
        assertThat(response.links()).isEmpty();
        assertThat(response.size()).isZero();
    }

    @Test
    void shouldAddAndGetLink() throws Exception {
        mockMvc.perform(post("/scrapper/api/v1/tg-chat/{id}", testChatId))
            .andExpect(status().isOk());

        AddLinkRequest addLinkRequest = new AddLinkRequest(
            "https://github.com/testuser/testrepo",
            List.of("github", "test"),
            List.of("filter1")
        );

        MvcResult addResult = mockMvc.perform(post("/scrapper/api/v1/links")
                .header("Tg-Chat-Id", testChatId)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(addLinkRequest)))
            .andExpect(status().isOk())
            .andReturn();

        LinkResponse addResponse = objectMapper.readValue(
            addResult.getResponse().getContentAsString(),
            LinkResponse.class
        );

        assertThat(addResponse).isNotNull();
        assertThat(addResponse.url()).isEqualTo("https://github.com/testuser/testrepo");
        assertThat(addResponse.tags()).containsExactlyInAnyOrder("github", "test");
        assertThat(addResponse.filters()).containsExactlyInAnyOrder("filter1");

        MvcResult getResult = mockMvc.perform(get("/scrapper/api/v1/links")
                .header("Tg-Chat-Id", testChatId))
            .andExpect(status().isOk())
            .andReturn();

        ListLinksResponse getResponse = objectMapper.readValue(
            getResult.getResponse().getContentAsString(),
            ListLinksResponse.class
        );

        assertThat(getResponse).isNotNull();
        assertThat(getResponse.size()).isEqualTo(1);
        assertThat(getResponse.links()).hasSize(1);
        assertThat(getResponse.links().getFirst().url()).isEqualTo("https://github.com/testuser/testrepo");
    }

    @Test
    void shouldRemoveLink() throws Exception {
        // Регистрируем чат
        mockMvc.perform(post("/scrapper/api/v1/tg-chat/{id}", testChatId))
            .andExpect(status().isOk());

        AddLinkRequest addLinkRequest = new AddLinkRequest(
            "https://example.com/to-be-removed",
            List.of("example"),
            List.of("temp")
        );

        mockMvc.perform(post("/scrapper/api/v1/links")
                .header("Tg-Chat-Id", testChatId)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(addLinkRequest)))
            .andExpect(status().isOk());

        RemoveLinkRequest removeLinkRequest = new RemoveLinkRequest("https://example.com/to-be-removed");

        MvcResult removeResult = mockMvc.perform(delete("/scrapper/api/v1/links")
                .header("Tg-Chat-Id", testChatId)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(removeLinkRequest)))
            .andExpect(status().isOk())
            .andReturn();

        LinkResponse removeResponse = objectMapper.readValue(
            removeResult.getResponse().getContentAsString(),
            LinkResponse.class
        );

        assertThat(removeResponse).isNotNull();
        assertThat(removeResponse.url()).isEqualTo("https://example.com/to-be-removed");

        MvcResult getResult = mockMvc.perform(get("/scrapper/api/v1/links")
                .header("Tg-Chat-Id", testChatId))
            .andExpect(status().isOk())
            .andReturn();

        ListLinksResponse getResponse = objectMapper.readValue(
            getResult.getResponse().getContentAsString(),
            ListLinksResponse.class
        );

        assertThat(getResponse.links()).isEmpty();
        assertThat(getResponse.size()).isZero();
    }

    @Test
    void shouldDeleteChat() throws Exception {
        mockMvc.perform(post("/scrapper/api/v1/tg-chat/{id}", testChatId))
            .andExpect(status().isOk());

        AddLinkRequest addLinkRequest = new AddLinkRequest(
            "https://example.org/some-link",
            List.of("example"),
            List.of("test")
        );

        mockMvc.perform(post("/scrapper/api/v1/links")
                .header("Tg-Chat-Id", testChatId)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(addLinkRequest)))
            .andExpect(status().isOk());

        mockMvc.perform(delete("/scrapper/api/v1/tg-chat/{id}", testChatId))
            .andExpect(status().isOk());

        mockMvc.perform(get("/scrapper/api/v1/links")
                .header("Tg-Chat-Id", testChatId))
            .andExpect(status().isNotFound());
    }
}
