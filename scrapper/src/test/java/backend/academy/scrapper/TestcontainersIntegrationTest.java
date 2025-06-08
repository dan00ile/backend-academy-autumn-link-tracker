package backend.academy.scrapper;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class TestcontainersIntegrationTest extends BaseSqlIntegrationTest {

    @Test
    void contextLoads() {
        assertThat(jdbcTemplate).isNotNull();
    }

    @Test
    void databaseIsAccessible() {
        Integer result = jdbcTemplate.queryForObject("SELECT 1", Integer.class);
        assertThat(result).isEqualTo(1);
    }

    @Test
    void tablesExist() {
        Integer chatTableExists = jdbcTemplate.queryForObject(
            "SELECT COUNT(*) FROM information_schema.tables WHERE table_name = 'chats'",
            Integer.class
        );
        assertThat(chatTableExists).isEqualTo(1);

        Integer linkTableExists = jdbcTemplate.queryForObject(
            "SELECT COUNT(*) FROM information_schema.tables WHERE table_name = 'links'",
            Integer.class
        );
        assertThat(linkTableExists).isEqualTo(1);
    }

    @Test
    void canInsertAndSelectData() {
        long testChatId = 999999L;

        jdbcTemplate.update("INSERT INTO chats (id) VALUES (?)", testChatId);

        Integer count = jdbcTemplate.queryForObject(
            "SELECT COUNT(*) FROM chats WHERE id = ?",
            Integer.class,
            testChatId
        );
        assertThat(count).isEqualTo(1);

        jdbcTemplate.update("DELETE FROM chats WHERE id = ?", testChatId);
    }
}
