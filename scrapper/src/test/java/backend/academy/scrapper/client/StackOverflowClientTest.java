package backend.academy.scrapper.client;

import backend.academy.scrapper.ScrapperConfig;
import main.java.backend.academy.exception.InvalidLinkException;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class StackOverflowClientTest {
    private static StackOverflowClient stackOverflowClient;
    @BeforeAll
    static void setup() {
        ScrapperConfig.GithubCredentials githubCredentials = new ScrapperConfig.GithubCredentials("--", "--");
        ScrapperConfig.StackOverflowCredentials stackOverflowCredentials =
            new ScrapperConfig.StackOverflowCredentials("--", "--", "--");

        ScrapperConfig scrapperConfig = new ScrapperConfig(githubCredentials, stackOverflowCredentials);
        stackOverflowClient = new StackOverflowClient(scrapperConfig);
    }


    @Test
    void extractQuestionId_ShouldReturnId_WhenUrlIsValid() {
        String url = "https://stackoverflow.com/questions/12345678/how-to-test-methods";
        String expectedId = "12345678";

        String actualId = stackOverflowClient.extractQuestionId(url);

        assertThat(actualId).isEqualTo(expectedId);
    }

    @Test
    void extractQuestionId_ShouldReturnId_WhenUrlHasTrailingSlash() {
        String url = "https://stackoverflow.com/questions/87654321/";
        String expectedId = "87654321";

        String actualId = stackOverflowClient.extractQuestionId(url);

        assertThat(actualId).isEqualTo(expectedId);
    }

    @Test
    void extractQuestionId_ShouldThrowException_WhenUrlHasNoQuestionId() {
        String url = "https://stackoverflow.com/questions/";

        assertThatThrownBy(() -> stackOverflowClient.extractQuestionId(url))
            .isInstanceOf(InvalidLinkException.class)
            .hasMessageContaining("Некорректный формат ссылки");
    }

    @Test
    void extractQuestionId_ShouldThrowException_WhenUrlIsInvalid() {
        String url = "https://example.com/not-a-stackoverflow-link";

        assertThatThrownBy(() -> stackOverflowClient.extractQuestionId(url))
            .isInstanceOf(InvalidLinkException.class)
            .hasMessageContaining("Некорректный формат ссылки");
    }

}
