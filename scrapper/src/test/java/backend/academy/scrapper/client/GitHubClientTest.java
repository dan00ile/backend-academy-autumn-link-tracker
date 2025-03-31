package backend.academy.scrapper.client;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import backend.academy.scrapper.exception.InvalidLinkException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class GitHubClientTest {
    @InjectMocks
    private GitHubClient gitHubClient;

    @Test
    void shouldExtractRepoPathCorrectly() {
        String url = "https://github.com/user/repository";
        String expected = "/repos/user/repository";

        String actual = gitHubClient.extractRepoPath(url);

        assertThat(actual).isEqualTo(expected);
    }

    @Test
    void shouldThrowExceptionForInvalidUrl() {
        String invalidUrl = "https://invalid.com/user/repository";

        assertThatThrownBy(() -> gitHubClient.extractRepoPath(invalidUrl))
                .isInstanceOf(InvalidLinkException.class)
                .hasMessage("Некорректная или неподдерживаемая ссылка");
    }

    @Test
    void shouldHandleTrailingSlash() {
        String url = "https://github.com/user/repository/";
        String expected = "/repos/user/repository";

        String actual = gitHubClient.extractRepoPath(url);

        assertThat(actual).isEqualTo(expected);
    }
}
