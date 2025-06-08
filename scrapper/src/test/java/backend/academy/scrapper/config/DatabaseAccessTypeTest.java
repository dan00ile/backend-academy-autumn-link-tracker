package backend.academy.scrapper.config;

import backend.academy.scrapper.BaseOrmIntegrationTest;
import backend.academy.scrapper.BaseSqlIntegrationTest;
import backend.academy.scrapper.service.ChatService;
import backend.academy.scrapper.service.LinkService;
import backend.academy.scrapper.service.impl.MySQLLinkService;
import backend.academy.scrapper.service.impl.MyOrmLinkService;
import backend.academy.scrapper.service.impl.OrmChatService;
import backend.academy.scrapper.service.impl.SqlChatService;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

import static org.assertj.core.api.Assertions.assertThat;

public class DatabaseAccessTypeTest {

    @Nested
    class SqlImplementationTest extends BaseSqlIntegrationTest {
        @Autowired
        private LinkService linkService;

        @Autowired
        private ChatService chatService;

        @Test
        void shouldUseSqlImplementations() {
            assertThat(linkService).isInstanceOf(MySQLLinkService.class);
            assertThat(chatService).isInstanceOf(SqlChatService.class);
        }
    }

    @Nested
    class OrmImplementationTest extends BaseOrmIntegrationTest {
        @Autowired
        private LinkService linkService;

        @Autowired
        private ChatService chatService;

        @Test
        void shouldUseOrmImplementations() {
            assertThat(linkService).isInstanceOf(MyOrmLinkService.class);
            assertThat(chatService).isInstanceOf(OrmChatService.class);
        }
    }
}
