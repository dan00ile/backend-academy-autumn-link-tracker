package backend.academy.scrapper.client;

import backend.academy.scrapper.dto.StackOverflowAnswer;
import backend.academy.scrapper.dto.StackOverflowChange;
import backend.academy.scrapper.dto.StackOverflowComment;
import backend.academy.scrapper.dto.StackOverflowCommentResponse;
import backend.academy.scrapper.dto.StackOverflowQuestion;
import backend.academy.scrapper.dto.StackOverflowAnswerResponse;
import backend.academy.scrapper.dto.StackOverflowQuestionResponse;
import backend.academy.scrapper.dto.StackOverflowUser;
import backend.academy.scrapper.exception.InvalidLinkException;
import backend.academy.scrapper.exception.NoResponceException;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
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
import reactor.core.publisher.Mono;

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
                    long lastActivityDate = question.lastActivityDate();
                    Instant instant = Instant.ofEpochSecond(lastActivityDate);
                    return LocalDateTime.ofInstant(instant, ZoneOffset.UTC);
                })
                .block();
    }

    @Override
    public List<StackOverflowChange> getNewChanges(String url, LocalDateTime since) {
        String questionId = extractQuestionId(url);
        List<StackOverflowChange> changes = new ArrayList<>();
        long sinceEpoch = since.toEpochSecond(ZoneOffset.UTC);

        log.info("Выполняем запрос к StackOverflow API по пути: {}", url);

        try {
            StackOverflowQuestionResponse questionResponse = webClient.get()
                .uri("/questions/{id}?site=stackoverflow", questionId)
                .retrieve()
                .bodyToMono(StackOverflowQuestionResponse.class)
                .block();

            if (questionResponse == null || questionResponse.items() == null || questionResponse.items().isEmpty()) {
                log.warn("Не удалось получить информацию о вопросе с id: {}", questionId);
                return changes;
            }

            StackOverflowQuestion question = questionResponse.items().getFirst();
            String questionTitle = question.title();

            StackOverflowAnswerResponse answersResponse = webClient.get()
                .uri("/questions/{id}/answers?site=stackoverflow&fromdate={since}", questionId, sinceEpoch)
                .retrieve()
                .bodyToMono(StackOverflowAnswerResponse.class)
                .block();

            List<StackOverflowAnswer> newAnswers = (answersResponse != null) ? answersResponse.items() : List.of();

            StackOverflowCommentResponse questionCommentsResponse = webClient.get()
                .uri("/questions/{id}/comments?site=stackoverflow&fromdate={since}", questionId, sinceEpoch)
                .retrieve()
                .bodyToMono(StackOverflowCommentResponse.class)
                .block();

            List<StackOverflowComment> newQuestionComments =
                (questionCommentsResponse != null) ? questionCommentsResponse.items() : List.of();

            StackOverflowAnswerResponse allAnswersResponse = webClient.get()
                .uri("/questions/{id}/answers?site=stackoverflow", questionId)
                .retrieve()
                .bodyToMono(StackOverflowAnswerResponse.class)
                .block();

            List<String> answerIds = new ArrayList<>();
            if (allAnswersResponse != null && allAnswersResponse.items() != null) {
                answerIds = allAnswersResponse.items().stream()
                    .map(answer -> String.valueOf(answer.answerId()))
                    .toList();
            }

            List<StackOverflowComment> newAnswerComments = new ArrayList<>();
            if (!answerIds.isEmpty()) {
                String ids = String.join(";", answerIds);
                StackOverflowCommentResponse answerCommentsResponse = webClient.get()
                    .uri("/answers/{ids}/comments?site=stackoverflow&fromdate={since}", ids, sinceEpoch)
                    .retrieve()
                    .bodyToMono(StackOverflowCommentResponse.class)
                    .block();

                if (answerCommentsResponse != null) {
                    newAnswerComments = answerCommentsResponse.items();
                }
            }

            if (newAnswers != null) {
                for (StackOverflowAnswer answer : newAnswers) {
                    String body = answer.body();
                    String preview = Optional.ofNullable(body)
                        .map(b -> b.length() > 200 ? b.substring(0, 200) : b)
                        .orElse("");
                    String username = Optional.ofNullable(answer.owner())
                        .map(StackOverflowUser::displayName)
                        .orElse("Unknown");
                    LocalDateTime creationTime = LocalDateTime.ofInstant(
                        Instant.ofEpochSecond(answer.creationDate()), ZoneOffset.UTC);
                    changes.add(new StackOverflowChange(
                        "answer", questionTitle, username, creationTime, preview));
                }
            }

            if (newQuestionComments != null) {
                for (StackOverflowComment comment : newQuestionComments) {
                    String body = comment.body();
                    if (body == null || comment.owner() == null || comment.owner().displayName() == null) {
                        System.out.println("Пропущен комментарий с отсутствующими данными: " + comment.creationDate());
                        continue;
                    }
                    String preview = body.length() > 200 ? body.substring(0, 200) : body;
                    String username = comment.owner().displayName();
                    LocalDateTime creationTime = LocalDateTime.ofInstant(
                        Instant.ofEpochSecond(comment.creationDate()), ZoneOffset.UTC);
                    changes.add(new StackOverflowChange(
                        "comment", questionTitle, username, creationTime, preview));
                }
            }

            if (newAnswerComments != null) {
                for (StackOverflowComment comment : newAnswerComments) {
                    String body = comment.body();
                    String preview = Optional.ofNullable(body)
                        .map(b -> b.length() > 200 ? b.substring(0, 200) : b)
                        .orElse("");
                    String username = Optional.ofNullable(comment.owner())
                        .map(StackOverflowUser::displayName)
                        .orElse("Unknown");
                    LocalDateTime creationTime = LocalDateTime.ofInstant(
                        Instant.ofEpochSecond(comment.creationDate()), ZoneOffset.UTC);
                    changes.add(new StackOverflowChange(
                        "comment", questionTitle, username, creationTime, preview));
                }
            }

        } catch (Exception e) {
            log.error("Ошибка при получении обновлений для ссылки: {}", url, e);
        }

        return changes;
    }

    public static void main(String[] args) {
        // Configure WebClient for StackOverflow API
        WebClient webClient = WebClient.builder()
            .baseUrl("https://api.stackexchange.com/2.3")
            .defaultHeader("Accept", "application/json")
            .build();

        // Create StackOverflowClient instance
        StackOverflowClient client = new StackOverflowClient(webClient);

        // Test URL
        String url = "https://stackoverflow.com/questions/79071558/custom-binning-boundary-to-approach-gaussian-histogram/79593677#79593677";

        try {
            // Test getLastUpdated
            LocalDateTime lastUpdated = client.getLastUpdated(url);
            log.info("Last updated time for URL {}: {}", url, lastUpdated);

            // Test getNewChanges (set 'since' to a few days ago to capture recent changes)
            LocalDateTime since = LocalDateTime.now(ZoneOffset.UTC).minusDays(5);
            List<StackOverflowChange> changes = client.getNewChanges(url, since);

            // Log changes
            if (changes.isEmpty()) {
                log.info("No new changes found for URL {} since {}", url, since);
            } else {
                log.info("Found {} new changes for URL {}:", changes.size(), url);
                for (StackOverflowChange change : changes) {
                    log.info(
                        "Type: {}, Question Title: {}, Username: {}, Creation Time: {}, Preview: {}",
                        change.type(),
                        change.questionTitle(),
                        change.username(),
                        change.creationTime(),
                        change.preview()
                    );
                }
            }
        } catch (InvalidLinkException e) {
            log.error("Invalid link: {}", url, e);
        } catch (NoResponceException e) {
            log.error("StackOverflow server unavailable for URL: {}", url, e);
        } catch (Exception e) {
            log.error("Unexpected error while processing URL: {}", url, e);
        }
    }
}
