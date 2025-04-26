package backend.academy.scrapper.client;

import backend.academy.scrapper.dto.StackOverflowAnswer;
import backend.academy.scrapper.dto.StackOverflowChange;
import backend.academy.scrapper.dto.StackOverflowComment;
import backend.academy.scrapper.dto.StackOverflowCommentResponse;
import backend.academy.scrapper.dto.StackOverflowQuestion;
import backend.academy.scrapper.dto.StackOverflowAnswerResponse;
import backend.academy.scrapper.dto.StackOverflowQuestionResponse;
import backend.academy.scrapper.exception.InvalidLinkException;
import backend.academy.scrapper.exception.NoResponceException;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatusCode;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;

@Slf4j
@Service
public class StackOverflowClient implements ExternalApiClient {
    private static final String INVALID_LINK_MESSAGE = "Некорректная или неподдерживаемая ссылка";
    private final WebClient webClient;

    public StackOverflowClient(WebClient stackOverflowWebClient) {
        this.webClient = stackOverflowWebClient;
    }

    public String extractQuestionId(String url) {
        String regex = ".*/questions/(\\d+).*";
        Pattern pattern = Pattern.compile(regex);
        Matcher matcher = pattern.matcher(url);

        if (!matcher.matches()) {
            throw new InvalidLinkException(INVALID_LINK_MESSAGE);
        }

        return matcher.group(1);
    }

    @Override
    public LocalDateTime getLastUpdated(String url) {
        String id = extractQuestionId(url);
        return webClient
                .get()
                .uri(uriBuilder -> uriBuilder
                        .path("/questions/{id}")
                        .queryParam("site", "stackoverflow")
                        .build(id))
                .retrieve()
                .onStatus(HttpStatusCode::is4xxClientError, response -> {
                    throw new InvalidLinkException(INVALID_LINK_MESSAGE);
                })
                .onStatus(HttpStatusCode::is5xxServerError, response -> {
                    String errorMessage = "Сервер StackOverflow недоступен";
                    throw new NoResponceException(errorMessage);
                })
                .bodyToMono(StackOverflowQuestionResponse.class)
                .map(response -> {
                    StackOverflowQuestion question = response.items().getFirst();
                    int lastActivityDate = question.lastActivityDate();
                    Instant instant = Instant.ofEpochSecond(lastActivityDate);
                    return LocalDateTime.ofInstant(instant, ZoneOffset.UTC);
                })
                .block();
    }

    public List<StackOverflowChange> getNewChanges(String url, LocalDateTime since) {
        String questionId = extractQuestionId(url);

        StackOverflowQuestion question = webClient.get()
            .uri("/questions/{id}?site=stackoverflow", questionId)
            .retrieve()
            .bodyToMono(StackOverflowQuestionResponse.class)
            .map(response -> response.items().getFirst())
            .block();
        String questionTitle = question.title();

        long sinceEpoch = since.toEpochSecond(ZoneOffset.UTC);

        List<StackOverflowAnswer> newAnswers = webClient.get()
            .uri("/questions/{id}/answers?site=stackoverflow&fromdate={since}", questionId, sinceEpoch)
            .retrieve()
            .bodyToMono(StackOverflowAnswerResponse.class)
            .map(StackOverflowAnswerResponse::items)
            .block();

        List<StackOverflowComment> newQuestionComments = webClient.get()
            .uri("/questions/{id}/comments?site=stackoverflow&fromdate={since}", questionId, sinceEpoch)
            .retrieve()
            .bodyToMono(StackOverflowCommentResponse.class)
            .map(StackOverflowCommentResponse::items)
            .block();

        List<String> answerIds = webClient.get()
            .uri("/questions/{id}/answers?site=stackoverflow", questionId)
            .retrieve()
            .bodyToMono(StackOverflowAnswerResponse.class)
            .map(response -> response.items().stream()
                .map(answer -> String.valueOf(answer.answerId()))
                .toList())
            .block();

        List<StackOverflowComment> newAnswerComments = new ArrayList<>();
        assert answerIds != null;
        if (!answerIds.isEmpty()) {
            String ids = String.join(";", answerIds);
            newAnswerComments = webClient.get()
                .uri("/answers/{ids}/comments?site=stackoverflow&fromdate={since}", ids, sinceEpoch)
                .retrieve()
                .bodyToMono(StackOverflowCommentResponse.class)
                .map(StackOverflowCommentResponse::items)
                .block();
        }

        List<StackOverflowChange> changes = new ArrayList<>();

        if (newAnswers != null) {
            for (StackOverflowAnswer answer : newAnswers) {
                String preview = answer.body().length() > 200 ? answer.body().substring(0, 200) : answer.body();
                LocalDateTime creationTime = LocalDateTime.ofInstant(
                    Instant.ofEpochSecond(answer.creationDate()), ZoneOffset.UTC);
                changes.add(new StackOverflowChange(
                    "answer", questionTitle, answer.owner().displayName(), creationTime, preview));
            }
        }

        if (newQuestionComments != null) {
            for (StackOverflowComment comment : newQuestionComments) {
                String preview = comment.body().length() > 200 ? comment.body().substring(0, 200) : comment.body();
                LocalDateTime creationTime = LocalDateTime.ofInstant(
                    Instant.ofEpochSecond(comment.creationDate()), ZoneOffset.UTC);
                changes.add(new StackOverflowChange(
                    "comment", questionTitle, comment.owner().displayName(), creationTime, preview));
            }
        }

        if (newAnswerComments != null) {
            for (StackOverflowComment comment : newAnswerComments) {
                String preview = comment.body().length() > 200 ? comment.body().substring(0, 200) : comment.body();
                LocalDateTime creationTime = LocalDateTime.ofInstant(
                    Instant.ofEpochSecond(comment.creationDate()), ZoneOffset.UTC);
                changes.add(new StackOverflowChange(
                    "comment", questionTitle, comment.owner().displayName(), creationTime, preview));
            }
        }

        return changes;
    }
}
