package backend.academy.scrapper.client;

import backend.academy.scrapper.ScrapperConfig;
import main.java.backend.academy.exception.InvalidLinkException;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class GitHubClientTest {
    private static ScrapperConfig scrapperConfig;
    @BeforeAll
    static void setup() {
        ScrapperConfig.GithubCredentials githubCredentials = new ScrapperConfig.GithubCredentials("--", "--");
        ScrapperConfig.StackOverflowCredentials stackOverflowCredentials =
            new ScrapperConfig.StackOverflowCredentials("--", "--", "--");

        scrapperConfig = new ScrapperConfig(githubCredentials, stackOverflowCredentials);
    }

    @Test
    void shouldExtractRepoPathCorrectly() {
        GitHubClient client = new GitHubClient(scrapperConfig);

        String url = "https://github.com/user/repository";
        String expected = "/repos/user/repository";

        String actual = client.extractRepoPath(url);

        assertThat(actual).isEqualTo(expected);
    }

    @Test
    void shouldThrowExceptionForInvalidUrl() {
        GitHubClient client = new GitHubClient(scrapperConfig);

        String invalidUrl = "https://invalid.com/user/repository";

        assertThatThrownBy(() -> client.extractRepoPath(invalidUrl))
            .isInstanceOf(InvalidLinkException.class)
            .hasMessage("Некорректная или неподдерживаемая ссылка");
    }

    @Test
    void shouldHandleTrailingSlash() {
        GitHubClient client = new GitHubClient(scrapperConfig);

        String url = "https://github.com/user/repository/";
        String expected = "/repos/user/repository";

        String actual = client.extractRepoPath(url);

        assertThat(actual).isEqualTo(expected);
    }
}
