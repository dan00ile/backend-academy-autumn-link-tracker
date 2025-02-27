package backend.academy.bot.client;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.web.client.RestTemplateBuilder;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class ScrapperClient {
    private final RestTemplate restTemplate;
    private final String baseUrl;

    @Autowired
    public ScrapperClient(RestTemplateBuilder builder, @Value("${scrapper.base-url}") String baseUrl) {
        this.restTemplate = builder.build();
        this.baseUrl = baseUrl;
    }

    public void registerChat(long chatId) {
        restTemplate.postForEntity(baseUrl + "api/v1/tg-chat/" + chatId, null, Void.class);
    }

    public void addLink(long chatId, String link, List<String> tags, List<String> filters) {
        HttpHeaders headers = new HttpHeaders();
        headers.set("Tg-Chat-Id", String.valueOf(chatId));
        Map<String, Object> body = new HashMap<>();
        body.put("link", link);
        body.put("tags", tags);
        body.put("filters", filters);
        restTemplate.postForEntity(baseUrl + "/links", new HttpEntity<>(body, headers), LinkResponse.class);
    }

    public void removeLink(long chatId, String link) {
        HttpHeaders headers = new HttpHeaders();
        headers.set("Tg-Chat-Id", String.valueOf(chatId));
        Map<String, String> body = new HashMap<>();
        body.put("link", link);
        restTemplate.exchange(baseUrl + "/links", HttpMethod.DELETE, new HttpEntity<>(body, headers), Void.class);
    }

    public List<LinkResponse> getLinks(long chatId) {
        HttpHeaders headers = new HttpHeaders();
        headers.set("Tg-Chat-Id", String.valueOf(chatId));
        ResponseEntity<ListLinksResponse> response = restTemplate.exchange(
            baseUrl + "/links", HttpMethod.GET, new HttpEntity<>(headers), ListLinksResponse.class);
        return response.getBody().getLinks();
    }

}
