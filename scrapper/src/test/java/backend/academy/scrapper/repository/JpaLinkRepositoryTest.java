package backend.academy.scrapper.repository;

import backend.academy.scrapper.ScrapperTestConfiguration;
import backend.academy.scrapper.entity.Link;
import backend.academy.scrapper.repository.impl.orm.LinkRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.context.annotation.Import;
import org.testcontainers.junit.jupiter.Testcontainers;

import java.time.LocalDateTime;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
@Testcontainers
@Import(ScrapperTestConfiguration.class)
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
class JpaLinkRepositoryTest {

    @Autowired
    private LinkRepository linkRepository;

    @Test
    void shouldSaveLink() {
        Link link = Link.builder()
                .url("https://example.com")
                .lastUpdated(LocalDateTime.now())
                .build();

        Link savedLink = linkRepository.save(link);

        assertThat(savedLink.id()).isNotNull();
        assertThat(savedLink.url()).isEqualTo("https://example.com");
        assertThat(savedLink.lastUpdated()).isNotNull();
    }

    @Test
    void shouldFindLinkByUrl() {
        String url = "https://example.com/find-me";
        Link link = Link.builder()
                .url(url)
                .lastUpdated(LocalDateTime.now())
                .build();
        linkRepository.save(link);

        Optional<Link> foundLink = linkRepository.findByUrl(url);

        assertThat(foundLink).isPresent();
        assertThat(foundLink.get().url()).isEqualTo(url);
    }

    @Test
    void shouldReturnEmptyWhenLinkNotFound() {
        Optional<Link> notFoundLink = linkRepository.findByUrl("https://does-not-exist.com");

        assertThat(notFoundLink).isEmpty();
    }

    @Test
    void shouldUpdateLink() {
        Link link = Link.builder()
                .url("https://example.com/update-me")
                .lastUpdated(LocalDateTime.now().minusDays(1))
                .build();
        Link savedLink = linkRepository.save(link);

        LocalDateTime newUpdateTime = LocalDateTime.now();
        savedLink.lastUpdated(newUpdateTime);
        Link updatedLink = linkRepository.save(savedLink);

        assertThat(updatedLink.lastUpdated()).isEqualToIgnoringNanos(newUpdateTime);
    }

    @Test
    void shouldDeleteLink() {
        Link link = Link.builder()
                .url("https://example.com/delete-me")
                .lastUpdated(LocalDateTime.now())
                .build();
        Link savedLink = linkRepository.save(link);

        linkRepository.delete(savedLink);
        Optional<Link> foundLink = linkRepository.findById(savedLink.id());

        assertThat(foundLink).isEmpty();
    }
}
