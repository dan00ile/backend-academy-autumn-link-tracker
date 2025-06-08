package backend.academy.scrapper.service;

import backend.academy.scrapper.BaseOrmIntegrationTest;
import backend.academy.scrapper.entity.Chat;
import backend.academy.scrapper.entity.Link;
import backend.academy.scrapper.repository.impl.orm.ChatRepository;
import backend.academy.scrapper.repository.impl.orm.LinkRepository;
import backend.academy.scrapper.service.impl.MyOrmLinkService;
import backend.academy.scrapper.service.impl.OrmChatService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

import java.time.LocalDateTime;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;

class OrmServiceIntegrationTest extends BaseOrmIntegrationTest {

    @Autowired
    private LinkService linkService;

    @Autowired
    private ChatService chatService;

    @Autowired
    private LinkRepository linkRepository;

    @Autowired
    private ChatRepository chatRepository;

    @Test
    void shouldUseOrmImplementations() {
        assertThat(linkService).isInstanceOf(MyOrmLinkService.class);
        assertThat(chatService).isInstanceOf(OrmChatService.class);
    }

    @Test
    void shouldCreateAndFindLinkWithOrmService() {
        String url = "https://github.com/orm/test";
        LocalDateTime lastUpdated = LocalDateTime.now().withNano(0);

        Link createdLink = linkService.findOrCreateByUrl(url, lastUpdated);

        assertThat(createdLink).isNotNull();
        assertThat(createdLink.url()).isEqualTo(url);
        assertThat(createdLink.lastUpdated()).isEqualTo(lastUpdated);

        Optional<Link> foundLink = linkRepository.findByUrl(url);
        assertThat(foundLink).isPresent();
        assertThat(foundLink.get().id()).isEqualTo(createdLink.id());
    }

    @Test
    void shouldCreateChatWithOrmService() {
        long chatId = 987654321L;

        chatService.addChat(chatId);

        Optional<Chat> foundChat = chatRepository.findById(chatId);
        assertThat(foundChat).isPresent();
        assertThat(foundChat.get().id()).isEqualTo(chatId);
    }

    @Test
    void shouldCheckChatExistsWithOrmService() {
        long chatId = 111222333L;

        boolean existsBeforeAdd = chatService.chatExists(chatId);
        assertThat(existsBeforeAdd).isFalse();

        chatService.addChat(chatId);

        boolean existsAfterAdd = chatService.chatExists(chatId);
        assertThat(existsAfterAdd).isTrue();
    }

    @Test
    void shouldRemoveChatWithOrmService() {
        long chatId = 444555666L;
        chatService.addChat(chatId);

        boolean existsBeforeRemove = chatService.chatExists(chatId);
        assertThat(existsBeforeRemove).isTrue();

        chatService.removeChat(chatId);

        boolean existsAfterRemove = chatService.chatExists(chatId);
        assertThat(existsAfterRemove).isFalse();
    }

    @Test
    void shouldUpdateLinkWithOrmService() {
        String url = "https://github.com/orm/update-test";
        LocalDateTime initialTime = LocalDateTime.now().withNano(0).minusHours(1);
        LocalDateTime newTime = LocalDateTime.now().withNano(0);

        linkService.findOrCreateByUrl(url, initialTime);

        linkService.updateLastUpdatedForLink(url, newTime);

        Link updatedLink = linkService.findByUrl(url);
        assertThat(updatedLink.lastUpdated()).isEqualTo(newTime);
    }
} 