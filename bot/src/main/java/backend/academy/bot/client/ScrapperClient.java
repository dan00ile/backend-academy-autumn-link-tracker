package backend.academy.bot.client;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

@Service
public class ScrapperClient {
    private final WebClient webClient;

    public ScrapperClient(WebClient.Builder webClientBuilder, @Value("${scrapper.base-url}") String baseUrl) {
        this.webClient = webClientBuilder.baseUrl(baseUrl).build();
    }

    public void registerChat(long chatId) {
        webClient.post()
            .uri("/tg-chat/{id}", chatId)
            .retrieve()
            .bodyToMono(Void.class)
            .block();
    }

    public String addLink(long chatId, String link, List<String> tags, List<String> filters) {
        String tagsStr = tags != null ? String.join(",", tags) : "";
        String filtersStr = filters != null ? String.join(",", filters) : "";
        String linkData = link + ";" + tagsStr + ";" + filtersStr;

        return webClient.post()
            .uri("/links")
            .header("Tg-Chat-Id", String.valueOf(chatId))
            .contentType(MediaType.TEXT_PLAIN)
            .bodyValue(linkData)
            .accept(MediaType.TEXT_PLAIN)
            .retrieve()
            .bodyToMono(String.class)
            .block();
    }

    public void removeLink(long chatId, String link) {
        webClient.method(HttpMethod.DELETE)
            .uri("/links")
            .header("Tg-Chat-Id", String.valueOf(chatId))
            .contentType(MediaType.TEXT_PLAIN)
            .bodyValue(link)
            .accept(MediaType.TEXT_PLAIN)
            .retrieve()
            .bodyToMono(String.class)
            .block();
    }

    public List<String> getLinks(long chatId) {
        String response = webClient.get()
            .uri("/links")
            .header("Tg-Chat-Id", String.valueOf(chatId))
            .accept(MediaType.TEXT_PLAIN)
            .retrieve()
            .bodyToMono(String.class)
            .block();
        return response != null ? Arrays.asList(response.split("\n")) : Collections.emptyList();
    }
}
