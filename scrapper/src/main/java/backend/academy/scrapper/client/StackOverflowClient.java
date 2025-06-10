package backend.academy.scrapper.client;

import backend.academy.scrapper.dto.stackOverflow.StackOverflowAnswer;
import backend.academy.scrapper.dto.stackOverflow.StackOverflowAnswerResponse;
import backend.academy.scrapper.dto.stackOverflow.StackOverflowChange;
import backend.academy.scrapper.dto.stackOverflow.StackOverflowComment;
import backend.academy.scrapper.dto.stackOverflow.StackOverflowCommentResponse;
import backend.academy.scrapper.dto.stackOverflow.StackOverflowQuestion;
import backend.academy.scrapper.dto.stackOverflow.StackOverflowQuestionResponse;
import backend.academy.scrapper.dto.stackOverflow.StackOverflowUser;
import backend.academy.scrapper.exception.InvalidLinkException;
import backend.academy.scrapper.exception.NoResponceException;
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import io.github.resilience4j.retry.annotation.Retry;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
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
    private static final String QUESTION_PATTERN = ".*/questions/(\\d+).*";
    private final WebClient webClient;

    public StackOverflowClient(WebClient stackOverflowWebClient) {
        this.webClient = stackOverflowWebClient;
    }

    public String extractQuestionId(String url) {
        Pattern pattern = Pattern.compile(QUESTION_PATTERN);
        Matcher matcher = pattern.matcher(url);

        if (!matcher.matches()) {
            throw new InvalidLinkException(INVALID_LINK_MESSAGE);
        }

        return matcher.group(1);
    }

    @Override
    @Retry(name = "stackOverflowClient")
    @CircuitBreaker(name = "stackOverflowClient")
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
                    if (response == null
                            || response.items() == null
                            || response.items().isEmpty()) {
                        log.warn("Пустой ответ от StackOverflow API для ID: {}", id);
                        return LocalDateTime.now();
                    }
                    StackOverflowQuestion question = response.items().getFirst();
                    long lastActivityDate = question.lastActivityDate();
                    Instant instant = Instant.ofEpochSecond(lastActivityDate);
                    return LocalDateTime.ofInstant(instant, ZoneOffset.UTC);
                })
                .block();
    }

    @Override
    @Retry(name = "stackOverflowClient")
    @CircuitBreaker(name = "stackOverflowClient")
    public List<StackOverflowChange> getNewChanges(String url, LocalDateTime since) {
        String questionId = extractQuestionId(url);
        List<StackOverflowChange> changes = new ArrayList<>();
        long sinceEpoch = since.toEpochSecond(ZoneOffset.UTC);

        log.info("Выполняем запрос к StackOverflow API по пути: {}", url);

        try {
            StackOverflowQuestion question = fetchQuestion(questionId);
            if (question == null) {
                log.warn("Не удалось получить информацию о вопросе с id: {}", questionId);
                return changes;
            }

            String questionTitle = question.title();
            List<StackOverflowAnswer> newAnswers = fetchNewAnswers(questionId, sinceEpoch);
            List<StackOverflowComment> questionComments = fetchQuestionComments(questionId, sinceEpoch);
            List<String> answerIds = fetchAllAnswerIds(questionId);
            List<StackOverflowComment> answerComments = fetchAnswerComments(answerIds, sinceEpoch);

            changes.addAll(mapAnswersToChanges(newAnswers, questionTitle));
            changes.addAll(mapCommentsToChanges(questionComments, questionTitle));
            changes.addAll(mapCommentsToChanges(answerComments, questionTitle));
        } catch (Exception e) {
            log.error("Ошибка при получении обновлений для ссылки: {}", url, e);
        }

        return changes;
    }

    private List<StackOverflowChange> mapAnswersToChanges(List<StackOverflowAnswer> answers, String questionTitle) {
        return answers.stream()
                .map(answer -> {
                    String preview = getPreview(answer.body());
                    String username = Optional.ofNullable(answer.owner())
                            .map(StackOverflowUser::displayName)
                            .orElse("Unknown");
                    LocalDateTime time =
                            LocalDateTime.ofInstant(Instant.ofEpochSecond(answer.creationDate()), ZoneOffset.UTC);
                    return new StackOverflowChange("answer", questionTitle, username, time, preview);
                })
                .toList();
    }

    private List<StackOverflowChange> mapCommentsToChanges(List<StackOverflowComment> comments, String questionTitle) {
        return comments.stream()
                .filter(c -> c.body() != null && c.owner() != null && c.owner().displayName() != null)
                .map(comment -> {
                    String preview = getPreview(comment.body());
                    String username = comment.owner().displayName();
                    LocalDateTime time =
                            LocalDateTime.ofInstant(Instant.ofEpochSecond(comment.creationDate()), ZoneOffset.UTC);
                    return new StackOverflowChange("comment", questionTitle, username, time, preview);
                })
                .toList();
    }

    private String getPreview(String body) {
        return Optional.ofNullable(body)
                .map(b -> b.length() > 200 ? b.substring(0, 200) : b)
                .orElse("");
    }

    private StackOverflowQuestion fetchQuestion(String questionId) {
        try {
            StackOverflowQuestionResponse response = webClient
                    .get()
                    .uri("/questions/{id}?site=stackoverflow", questionId)
                    .retrieve()
                    .bodyToMono(StackOverflowQuestionResponse.class)
                    .block();
            return (response != null
                            && response.items() != null
                            && !response.items().isEmpty())
                    ? response.items().getFirst()
                    : null;
        } catch (Exception e) {
            log.warn("Ошибка при получении вопроса с ID {}: {}", questionId, e.getMessage());
            return null;
        }
    }

    private List<StackOverflowAnswer> fetchNewAnswers(String questionId, long sinceEpoch) {
        try {
            StackOverflowAnswerResponse response = webClient
                    .get()
                    .uri("/questions/{id}/answers?site=stackoverflow&fromdate={since}", questionId, sinceEpoch)
                    .retrieve()
                    .bodyToMono(StackOverflowAnswerResponse.class)
                    .block();
            return (response != null && response.items() != null) ? response.items() : List.of();
        } catch (Exception e) {
            log.warn("Ошибка при получении ответов для вопроса {}: {}", questionId, e.getMessage());
            return List.of();
        }
    }

    private List<StackOverflowComment> fetchQuestionComments(String questionId, long sinceEpoch) {
        try {
            StackOverflowCommentResponse response = webClient
                    .get()
                    .uri("/questions/{id}/comments?site=stackoverflow&fromdate={since}", questionId, sinceEpoch)
                    .retrieve()
                    .bodyToMono(StackOverflowCommentResponse.class)
                    .block();
            return (response != null && response.items() != null) ? response.items() : List.of();
        } catch (Exception e) {
            log.warn("Ошибка при получении комментариев к вопросу {}: {}", questionId, e.getMessage());
            return List.of();
        }
    }

    private List<String> fetchAllAnswerIds(String questionId) {
        try {
            StackOverflowAnswerResponse response = webClient
                    .get()
                    .uri("/questions/{id}/answers?site=stackoverflow", questionId)
                    .retrieve()
                    .bodyToMono(StackOverflowAnswerResponse.class)
                    .block();

            if (response == null || response.items() == null) {
                return List.of();
            }
            return response.items().stream()
                    .map(answer -> String.valueOf(answer.answerId()))
                    .toList();
        } catch (Exception e) {
            log.warn("Ошибка при получении ID ответов для вопроса {}: {}", questionId, e.getMessage());
            return List.of();
        }
    }

    private List<StackOverflowComment> fetchAnswerComments(List<String> answerIds, long sinceEpoch) {
        if (answerIds.isEmpty()) return List.of();

        try {
            String ids = String.join(";", answerIds);
            StackOverflowCommentResponse response = webClient
                    .get()
                    .uri("/answers/{ids}/comments?site=stackoverflow&fromdate={since}", ids, sinceEpoch)
                    .retrieve()
                    .bodyToMono(StackOverflowCommentResponse.class)
                    .block();

            return (response != null && response.items() != null) ? response.items() : List.of();
        } catch (Exception e) {
            log.warn("Ошибка при получении комментариев к ответам {}: {}", answerIds, e.getMessage());
            return List.of();
        }
    }
}
