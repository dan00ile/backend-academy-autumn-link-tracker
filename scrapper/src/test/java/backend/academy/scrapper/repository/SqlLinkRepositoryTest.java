package backend.academy.scrapper.repository;

import backend.academy.scrapper.IntegrationTestBase;
import backend.academy.scrapper.TestConfig;
import backend.academy.scrapper.dto.LinkDTO;
import backend.academy.scrapper.dto.LinkResponse;
import backend.academy.scrapper.entity.Link;
import backend.academy.scrapper.repository.impl.SqlLinkRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.ActiveProfiles;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
@Import(TestConfig.class)
@ActiveProfiles("test")
class SqlLinkRepositoryTest extends IntegrationTestBase {
    @Autowired
    private SqlLinkRepository linkRepository;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    private final Long testChatId = 123456789L;

    @BeforeEach
    void setUp() {
        jdbcTemplate.update("DELETE FROM chat_link_tags");
        jdbcTemplate.update("DELETE FROM chat_link_filters");
        jdbcTemplate.update("DELETE FROM chat_links");
        jdbcTemplate.update("DELETE FROM chat_tags");
        jdbcTemplate.update("DELETE FROM links");
        jdbcTemplate.update("DELETE FROM tags");
        jdbcTemplate.update("DELETE FROM filters");
        jdbcTemplate.update("DELETE FROM chats");
    }

    @Test
    void shouldAddChat() {
        linkRepository.addChat(testChatId);

        Integer count = jdbcTemplate.queryForObject(
            "SELECT COUNT(*) FROM chats WHERE id = ?",
            Integer.class,
            testChatId
        );

        assertThat(count).isEqualTo(1);
    }

    @Test
    void shouldRemoveChat() {
        linkRepository.addChat(testChatId);


        LinkDTO linkDTO = new LinkDTO(
            "https://example.com",
            Arrays.asList("java"),
            Arrays.asList("filter1"),
            LocalDateTime.now()
        );

        linkRepository.addLink(testChatId, linkDTO);

        linkRepository.removeChat(testChatId);

        Integer chatCount = jdbcTemplate.queryForObject(
            "SELECT COUNT(*) FROM chats WHERE id = ?",
            Integer.class,
            testChatId
        );

        Integer chatLinkCount = jdbcTemplate.queryForObject(
            "SELECT COUNT(*) FROM chat_links WHERE chat_id = ?",
            Integer.class,
            testChatId
        );

        assertThat(chatCount).isZero();
        assertThat(chatLinkCount).isZero();
    }

    @Test
    void shouldAddLink() {
        linkRepository.addChat(testChatId);


        LinkDTO linkDTO = new LinkDTO(
            "https://example.com",
            Arrays.asList("java"),
            Arrays.asList("filter1"),
            LocalDateTime.now()
        );


        Long linkId = linkRepository.addLink(testChatId, linkDTO);

        assertThat(linkId).isPositive();

        Integer linkCount = jdbcTemplate.queryForObject(
            "SELECT COUNT(*) FROM links WHERE url = ?",
            Integer.class,
            linkDTO.url()
        );
        assertThat(linkCount).isEqualTo(1);

        Integer chatLinkCount = jdbcTemplate.queryForObject(
            "SELECT COUNT(*) FROM chat_links WHERE chat_id = ? AND link_id = ?",
            Integer.class,
            testChatId, linkId
        );
        assertThat(chatLinkCount).isEqualTo(1);

        Integer tagCount = jdbcTemplate.queryForObject(
            "SELECT COUNT(*) FROM chat_link_tags WHERE chat_id = ? AND link_id = ?",
            Integer.class,
            testChatId, linkId
        );
        assertThat(tagCount).isEqualTo(2);

        Integer filterCount = jdbcTemplate.queryForObject(
            "SELECT COUNT(*) FROM chat_link_filters WHERE chat_id = ? AND link_id = ?",
            Integer.class,
            testChatId, linkId
        );
        assertThat(filterCount).isEqualTo(2);
    }

    @Test
    void shouldGetChatLinks() {
        linkRepository.addChat(testChatId);


        LinkDTO linkDTO1 = new LinkDTO(
            "https://example1.com",
            Arrays.asList("java"),
            Arrays.asList("filter1"),
            LocalDateTime.now()
        );


        LinkDTO linkDTO2 = new LinkDTO(
            "https://example2.com",
            Arrays.asList("java"),
            Arrays.asList("filter1"),
            LocalDateTime.now()
        );


        linkRepository.addLink(testChatId, linkDTO1);
        linkRepository.addLink(testChatId, linkDTO2);

        List<LinkResponse> chatLinks = linkRepository.getChatLinks(testChatId);

        assertThat(chatLinks).hasSize(2);
        assertThat(chatLinks).extracting(LinkResponse::url)
            .containsExactlyInAnyOrder("https://example1.com", "https://example2.com");
    }

    @Test
    void shouldRemoveLink() {
        linkRepository.addChat(testChatId);

        String url = "https://example-to-remove.com";
        LinkDTO linkDTO = new LinkDTO(
            url,
            Arrays.asList("java"),
            Arrays.asList("filter1"),
            LocalDateTime.now()
        );


        linkRepository.addLink(testChatId, linkDTO);

        LinkResponse removedLink = linkRepository.removeLink(testChatId, url);

        assertThat(removedLink).isNotNull();
        assertThat(removedLink.url()).isEqualTo(url);

        Integer chatLinkCount = jdbcTemplate.queryForObject(
            "SELECT COUNT(*) FROM chat_links WHERE chat_id = ? AND link_id = ?",
            Integer.class,
            testChatId, removedLink.id()
        );
        assertThat(chatLinkCount).isZero();

        Integer tagCount = jdbcTemplate.queryForObject(
            "SELECT COUNT(*) FROM chat_link_tags WHERE chat_id = ? AND link_id = ?",
            Integer.class,
            testChatId, removedLink.id()
        );
        assertThat(tagCount).isZero();

        Integer filterCount = jdbcTemplate.queryForObject(
            "SELECT COUNT(*) FROM chat_link_filters WHERE chat_id = ? AND link_id = ?",
            Integer.class,
            testChatId, removedLink.id()
        );
        assertThat(filterCount).isZero();
    }

    @Test
    void shouldUpdateLastUpdatedForLink() {
        linkRepository.addChat(testChatId);

        String url = "https://example-to-update.com";
        LinkDTO linkDTO = new LinkDTO(
            url,
            Arrays.asList("java"),
            Arrays.asList("filter1"),
            LocalDateTime.now().minusDays(1)
        );

        linkRepository.addLink(testChatId, linkDTO);

        LocalDateTime newTime = LocalDateTime.now();

        linkRepository.updateLastUpdatedForLink(url, newTime);

        LocalDateTime updatedTime = jdbcTemplate.queryForObject(
            "SELECT last_updated FROM links WHERE url = ?",
            LocalDateTime.class,
            url
        );

        assertThat(updatedTime).isEqualToIgnoringNanos(newTime);
    }

    @Test
    void shouldGetChatIdsByLink() {
        long chatId1 = 11111L;
        long chatId2 = 22222L;

        linkRepository.addChat(chatId1);
        linkRepository.addChat(chatId2);

        String url = "https://shared-link.com";
        LinkDTO linkDTO = new LinkDTO(
            url,
            Arrays.asList("java"),
            Arrays.asList("filter1"),
            LocalDateTime.now().minusDays(1)
        );

        linkRepository.addLink(chatId1, linkDTO);
        linkRepository.addLink(chatId2, linkDTO);

        List<Long> chatIds = linkRepository.getChatIdsByLink(url);

        assertThat(chatIds).hasSize(2);
        assertThat(chatIds).containsExactlyInAnyOrder(chatId1, chatId2);
    }

    @Test
    void shouldGetAllLinks() {
        linkRepository.addChat(testChatId);
        for (int i = 1; i <= 5; i++) {
            LinkDTO linkDTO = new LinkDTO(
                "https://example" + i + ".com",
                Arrays.asList("java"),
                Arrays.asList("filter1"),
                LocalDateTime.now()
            );
            linkRepository.addLink(testChatId, linkDTO);
        }

        List<Link> allLinks = linkRepository.getAllLinks(0, 3);

        assertThat(allLinks).hasSize(3);

        List<Link> secondBatch = linkRepository.getAllLinks(3, 3);
        assertThat(secondBatch).hasSize(2);
    }
}
