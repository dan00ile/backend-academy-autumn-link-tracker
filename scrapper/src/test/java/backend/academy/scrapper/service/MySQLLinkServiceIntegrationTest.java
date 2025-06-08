package backend.academy.scrapper.service;

import backend.academy.scrapper.BaseSqlIntegrationTest;
import backend.academy.scrapper.entity.Link;
import backend.academy.scrapper.exception.LinkNotFoundException;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

import java.time.LocalDateTime;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class MySQLLinkServiceIntegrationTest extends BaseSqlIntegrationTest {

    @Autowired
    private LinkService linkService;

    @Test
    void findOrCreateByUrl_IntegrationTest() {
        String url = "https://github.com/integration/test";
        LocalDateTime lastUpdated = LocalDateTime.now().withNano(0);

        Link firstResult = linkService.findOrCreateByUrl(url, lastUpdated);

        assertThat(firstResult).isNotNull();
        assertThat(firstResult.url()).isEqualTo(url);
        assertThat(firstResult.lastUpdated()).isEqualTo(lastUpdated);
        assertThat(firstResult.id()).isNotNull();

        Link secondResult = linkService.findOrCreateByUrl(url, lastUpdated.plusMinutes(1));

        assertThat(secondResult.id()).isEqualTo(firstResult.id());
        assertThat(secondResult.url()).isEqualTo(url);
    }

    @Test
    void findByUrl_IntegrationTest() {
        String url = "https://github.com/integration/findtest";
        LocalDateTime lastUpdated = LocalDateTime.now().withNano(0);
        
        Link createdLink = linkService.findOrCreateByUrl(url, lastUpdated);

        Link foundLink = linkService.findByUrl(url);

        assertThat(foundLink).isNotNull();
        assertThat(foundLink.id()).isEqualTo(createdLink.id());
        assertThat(foundLink.url()).isEqualTo(url);
    }

    @Test
    void findByUrl_ShouldThrowException_WhenLinkNotFound_IntegrationTest() {
        String nonExistentUrl = "https://github.com/nonexistent/repo";

        assertThatThrownBy(() -> linkService.findByUrl(nonExistentUrl))
            .isInstanceOf(LinkNotFoundException.class);
    }

    @Test
    void updateLastUpdatedForLink_IntegrationTest() {
        String url = "https://github.com/integration/updatetest";
        LocalDateTime initialLastUpdated = LocalDateTime.now().withNano(0);
        LocalDateTime newLastUpdated = initialLastUpdated.plusHours(1);

        linkService.findOrCreateByUrl(url, initialLastUpdated);

        linkService.updateLastUpdatedForLink(url, newLastUpdated);

        Link updatedLink = linkService.findByUrl(url);
        assertThat(updatedLink.lastUpdated()).isEqualTo(newLastUpdated);
    }

    @Test
    void getAllLinks_IntegrationTest() {
        String url1 = "https://github.com/integration/test1";
        String url2 = "https://github.com/integration/test2";
        LocalDateTime now = LocalDateTime.now().withNano(0);

        linkService.findOrCreateByUrl(url1, now);
        linkService.findOrCreateByUrl(url2, now.plusMinutes(1));

        List<Link> allLinks = linkService.getAllLinks(0, 10);

        assertThat(allLinks).hasSize(2);
        assertThat(allLinks.stream().map(Link::url))
            .containsExactlyInAnyOrder(url1, url2);
    }
} 