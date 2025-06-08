package backend.academy.scrapper.controller;

import backend.academy.scrapper.BaseSqlIntegrationTest;
import backend.academy.scrapper.dto.AddLinkRequest;
import backend.academy.scrapper.dto.LinkResponse;
import backend.academy.scrapper.dto.ListLinksResponse;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.testcontainers.junit.jupiter.Testcontainers;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@Testcontainers
@Import(backend.academy.scrapper.config.ModernMockedClientsTestConfiguration.class)
class ScrapperControllerMockTest extends BaseSqlIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    private final long testChatId = 12345L;

    @Test
    void shouldAddGitHubLinkSuccessfully() throws Exception {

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
    }

    @Test
    void shouldAddStackOverflowLinkSuccessfully() throws Exception {

        mockMvc.perform(post("/scrapper/api/v1/tg-chat/{id}", testChatId))
            .andExpect(status().isOk());

        AddLinkRequest addLinkRequest = new AddLinkRequest(
            "https://stackoverflow.com/questions/123456/test-question",
            List.of("stackoverflow", "java"),
            List.of("answers")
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
        assertThat(addResponse.url()).isEqualTo("https://stackoverflow.com/questions/123456/test-question");
        assertThat(addResponse.tags()).containsExactlyInAnyOrder("stackoverflow", "java");
        assertThat(addResponse.filters()).containsExactlyInAnyOrder("answers");
    }

    @Test
    void shouldGetLinksAfterAdding() throws Exception {

        mockMvc.perform(post("/scrapper/api/v1/tg-chat/{id}", testChatId))
            .andExpect(status().isOk());

        AddLinkRequest addLinkRequest = new AddLinkRequest(
            "https://github.com/user/repo",
            List.of("github"),
            List.of("issues")
        );

        mockMvc.perform(post("/scrapper/api/v1/links")
                .header("Tg-Chat-Id", testChatId)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(addLinkRequest)))
            .andExpect(status().isOk());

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
        assertThat(getResponse.links().getFirst().url()).isEqualTo("https://github.com/user/repo");
    }

    @Test
    void shouldReturn400ForInvalidLink() throws Exception {
        mockMvc.perform(post("/scrapper/api/v1/tg-chat/{id}", testChatId))
            .andExpect(status().isOk());

        AddLinkRequest addLinkRequest = new AddLinkRequest(
            "https://invalid-site.com/link",
            List.of("invalid"),
            List.of("test")
        );

        mockMvc.perform(post("/scrapper/api/v1/links")
                .header("Tg-Chat-Id", testChatId)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(addLinkRequest)))
            .andExpect(status().isBadRequest());
    }

    @Test
    void shouldReturn404ForNonExistentChat() throws Exception {
        MvcResult getResult = mockMvc.perform(get("/scrapper/api/v1/links")
                .header("Tg-Chat-Id", 99999L))
            .andExpect(status().isNotFound())
            .andReturn();

        assertThat(getResult.getResponse().getContentAsString())
            .contains("Чат не найден");
    }
} 