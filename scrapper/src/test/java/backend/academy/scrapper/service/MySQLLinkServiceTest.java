package backend.academy.scrapper.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

import backend.academy.scrapper.entity.Link;
import backend.academy.scrapper.exception.LinkNotFoundException;
import backend.academy.scrapper.repository.LinkRepository;
import backend.academy.scrapper.service.impl.MySQLLinkService;
import java.time.LocalDateTime;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.dao.EmptyResultDataAccessException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;

@ExtendWith(MockitoExtension.class)
class MySQLLinkServiceTest {

    @Mock
    private LinkRepository linkRepository;

    @Mock
    private JdbcTemplate jdbcTemplate;

    private MySQLLinkService linkService;

    @BeforeEach
    void setUp() {
        linkService = new MySQLLinkService(linkRepository, jdbcTemplate);
    }

    @Test
    void findOrCreateByUrl_ShouldReturnExistingLink_WhenLinkExists() {
        String url = "https://github.com/test/repo";
        LocalDateTime lastUpdated = LocalDateTime.now();
        Link existingLink = new Link();
        existingLink.id(1L);
        existingLink.url(url);
        existingLink.lastUpdated(lastUpdated);

        when(jdbcTemplate.queryForObject(anyString(), any(RowMapper.class), eq(url)))
                .thenReturn(existingLink);

        Link result = linkService.findOrCreateByUrl(url, lastUpdated);

        assertThat(result).isNotNull();
        assertThat(result.url()).isEqualTo(url);
        assertThat(result.id()).isEqualTo(1L);
        verify(jdbcTemplate, times(1)).queryForObject(anyString(), any(RowMapper.class), eq(url));
        verify(jdbcTemplate, never()).queryForObject(anyString(), eq(Long.class), any(), any());
    }

    @Test
    void findOrCreateByUrl_ShouldCreateNewLink_WhenLinkDoesNotExist() {
        String url = "https://github.com/test/repo";
        LocalDateTime lastUpdated = LocalDateTime.now();
        Long newLinkId = 2L;

        when(jdbcTemplate.queryForObject(anyString(), any(RowMapper.class), eq(url)))
                .thenThrow(new EmptyResultDataAccessException(1));
        when(jdbcTemplate.queryForObject(anyString(), eq(Long.class), eq(url), eq(lastUpdated)))
                .thenReturn(newLinkId);

        Link result = linkService.findOrCreateByUrl(url, lastUpdated);

        assertThat(result).isNotNull();
        assertThat(result.url()).isEqualTo(url);
        assertThat(result.id()).isEqualTo(newLinkId);
        assertThat(result.lastUpdated()).isEqualTo(lastUpdated);
        verify(jdbcTemplate, times(1)).queryForObject(anyString(), any(RowMapper.class), eq(url));
        verify(jdbcTemplate, times(1)).queryForObject(anyString(), eq(Long.class), eq(url), eq(lastUpdated));
    }

    @Test
    void findByUrl_ShouldReturnLink_WhenLinkExists() {
        String url = "https://github.com/test/repo";
        Link existingLink = new Link();
        existingLink.id(1L);
        existingLink.url(url);
        existingLink.lastUpdated(LocalDateTime.now());

        when(jdbcTemplate.queryForObject(anyString(), any(RowMapper.class), eq(url)))
                .thenReturn(existingLink);

        Link result = linkService.findByUrl(url);

        assertThat(result).isNotNull();
        assertThat(result.url()).isEqualTo(url);
        assertThat(result.id()).isEqualTo(1L);
    }

    @Test
    void findByUrl_ShouldThrowException_WhenLinkDoesNotExist() {
        String url = "https://github.com/nonexistent/repo";

        when(jdbcTemplate.queryForObject(anyString(), any(RowMapper.class), eq(url)))
                .thenThrow(new EmptyResultDataAccessException(1));

        assertThatThrownBy(() -> linkService.findByUrl(url))
                .isInstanceOf(LinkNotFoundException.class)
                .hasMessageContaining("Ссылка не найдена: " + url);
    }

    @Test
    void updateLastUpdatedForLink_ShouldCallRepository() {
        String url = "https://github.com/test/repo";
        LocalDateTime newLastUpdated = LocalDateTime.now();

        linkService.updateLastUpdatedForLink(url, newLastUpdated);

        verify(linkRepository, times(1)).updateLastUpdatedForLink(url, newLastUpdated);
    }

    @Test
    void getAllLinks_ShouldReturnLinksFromRepository() {
        int offset = 0;
        int batchSize = 10;
        List<Link> expectedLinks =
                List.of(createTestLink(1L, "https://github.com/test1"), createTestLink(2L, "https://github.com/test2"));

        when(linkRepository.getAllLinks(offset, batchSize)).thenReturn(expectedLinks);

        List<Link> result = linkService.getAllLinks(offset, batchSize);

        assertThat(result).hasSize(2);
        assertThat(result).isEqualTo(expectedLinks);
        verify(linkRepository, times(1)).getAllLinks(offset, batchSize);
    }

    private Link createTestLink(Long id, String url) {
        Link link = new Link();
        link.id(id);
        link.url(url);
        link.lastUpdated(LocalDateTime.now());
        return link;
    }
}
