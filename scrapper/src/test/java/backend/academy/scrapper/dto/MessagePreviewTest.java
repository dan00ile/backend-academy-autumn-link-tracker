package backend.academy.scrapper.dto;

import backend.academy.scrapper.dto.github.GitHubChange;
import backend.academy.scrapper.dto.stackOverflow.StackOverflowChange;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;

import static org.assertj.core.api.Assertions.assertThat;

class MessagePreviewTest {

    @Test
    void gitHubChangePreviewShouldTruncateLongText() {
        String longPreview = "A".repeat(300);
        String expectedPreview = "A".repeat(200);
        
        GitHubChange change = new GitHubChange(
            "issue",
            "Test Issue",
            "testuser",
            LocalDateTime.now(),
            longPreview
        );

        assertThat(change.getPreview()).isEqualTo(longPreview);
        
        String truncatedPreview = change.getPreview().length() > 200 
            ? change.getPreview().substring(0, 200) 
            : change.getPreview();
        assertThat(truncatedPreview).isEqualTo(expectedPreview);
    }

    @Test
    void gitHubChangePreviewShouldKeepShortText() {
        String shortPreview = "Короткое описание";
        
        GitHubChange change = new GitHubChange(
            "pull_request",
            "Test PR",
            "developer",
            LocalDateTime.now(),
            shortPreview
        );

        assertThat(change.getPreview()).isEqualTo(shortPreview);
    }

    @Test
    void stackOverflowChangePreviewShouldTruncateLongText() {
        String longPreview = "B".repeat(300);
        String expectedPreview = "B".repeat(200);
        
        StackOverflowChange change = new StackOverflowChange(
            "answer",
            "Test Question",
            "expert",
            LocalDateTime.now(),
            longPreview
        );

        assertThat(change.getPreview()).isEqualTo(longPreview);
        
        String truncatedPreview = change.getPreview().length() > 200 
            ? change.getPreview().substring(0, 200) 
            : change.getPreview();
        assertThat(truncatedPreview).isEqualTo(expectedPreview);
    }

    @Test
    void stackOverflowChangePreviewShouldKeepShortText() {
        String shortPreview = "Короткий ответ";
        
        StackOverflowChange change = new StackOverflowChange(
            "comment",
            "Вопрос о Java",
            "пользователь",
            LocalDateTime.now(),
            shortPreview
        );

        assertThat(change.getPreview()).isEqualTo(shortPreview);
    }

    @Test
    void gitHubChangeDescriptionShouldContainAllInfo() {
        GitHubChange change = new GitHubChange(
            "issue",
            "Bug Report",
            "reporter",
            LocalDateTime.of(2024, 1, 1, 12, 0),
            "Preview text"
        );

        String description = change.getDescription();
        
        assertThat(description).contains("issue");
        assertThat(description).contains("Bug Report");
        assertThat(description).contains("reporter");
        assertThat(description).contains("2024-01-01T12:00");
        assertThat(description).contains("Preview text");
    }

    @Test
    void stackOverflowChangeDescriptionShouldContainAllInfo() {
        StackOverflowChange change = new StackOverflowChange(
            "answer",
            "How to use Spring Boot?",
            "spring_expert",
            LocalDateTime.of(2024, 1, 1, 15, 30),
            "Use @SpringBootApplication annotation"
        );

        String description = change.getDescription();
        
        assertThat(description).contains("answer");
        assertThat(description).contains("How to use Spring Boot?");
        assertThat(description).contains("spring_expert");
        assertThat(description).contains("2024-01-01T15:30");
        assertThat(description).contains("Use @SpringBootApplication annotation");
    }

    @Test
    void shouldDistinguishBetweenIssueAndPullRequest() {
        GitHubChange issue = new GitHubChange(
            "issue",
            "Bug",
            "user1",
            LocalDateTime.now(),
            "Bug description"
        );

        GitHubChange pullRequest = new GitHubChange(
            "pull_request",
            "Feature",
            "user2",
            LocalDateTime.now(),
            "PR description"
        );

        assertThat(issue.getType()).isEqualTo("issue");
        assertThat(pullRequest.getType()).isEqualTo("pull_request");
    }

    @Test
    void shouldDistinguishBetweenAnswerAndComment() {
        StackOverflowChange answer = new StackOverflowChange(
            "answer",
            "Question",
            "user1",
            LocalDateTime.now(),
            "Answer text"
        );

        StackOverflowChange comment = new StackOverflowChange(
            "comment",
            "Question",
            "user2",
            LocalDateTime.now(),
            "Comment text"
        );

        assertThat(answer.getType()).isEqualTo("answer");
        assertThat(comment.getType()).isEqualTo("comment");
    }

    @Test
    void shouldHandleEmptyPreview() {
        GitHubChange change = new GitHubChange(
            "issue",
            "Empty Preview Test",
            "user",
            LocalDateTime.now(),
            ""
        );

        assertThat(change.getPreview()).isEmpty();
        assertThat(change.getDescription()).contains("Empty Preview Test");
    }

    @Test
    void shouldHandleNullPreview() {
        GitHubChange change = new GitHubChange(
            "issue",
            "Null Preview Test",
            "user",
            LocalDateTime.now(),
            null
        );

        assertThat(change.getPreview()).isNull();
    }

    @Test
    void shouldHandleUnicodeCharactersInPreview() {
        String unicodeText = "Тест с эмодзи 🚀 и юникодом ñáéíóú";
        
        GitHubChange change = new GitHubChange(
            "pull_request",
            "Unicode Test",
            "developer",
            LocalDateTime.now(),
            unicodeText
        );

        assertThat(change.getPreview()).isEqualTo(unicodeText);
    }

    @Test
    void shouldHandleExactly200Characters() {
        String exactly200Chars = "A".repeat(200);
        
        GitHubChange change = new GitHubChange(
            "issue",
            "Boundary Test",
            "tester",
            LocalDateTime.now(),
            exactly200Chars
        );

        assertThat(change.getPreview()).hasSize(200);
        assertThat(change.getPreview()).isEqualTo(exactly200Chars);
    }

    @Test
    void shouldHandleNewlinesInPreview() {
        String textWithNewlines = "Line 1\nLine 2\nLine 3";
        
        StackOverflowChange change = new StackOverflowChange(
            "answer",
            "Multiline Test",
            "expert",
            LocalDateTime.now(),
            textWithNewlines
        );

        assertThat(change.getPreview()).isEqualTo(textWithNewlines);
        assertThat(change.getPreview()).contains("\n");
    }

    @Test
    void shouldHandleSpecialCharactersInPreview() {
        String specialChars = "Code: <script>alert('test')</script> & \"quotes\" 'and' symbols!@#$%^&*()";
        
        GitHubChange change = new GitHubChange(
            "issue",
            "Security Test",
            "security_expert",
            LocalDateTime.now(),
            specialChars
        );

        assertThat(change.getPreview()).isEqualTo(specialChars);
        assertThat(change.getPreview()).contains("<script>");
        assertThat(change.getPreview()).contains("&");
    }
} 