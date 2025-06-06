package backend.academy.scrapper.config;

import backend.academy.scrapper.repository.LinkRepository;
import backend.academy.scrapper.repository.impl.orm.ChatLinkRepository;
import backend.academy.scrapper.repository.impl.orm.ChatRepository;
import backend.academy.scrapper.repository.impl.orm.ChatTagRepository;
import backend.academy.scrapper.service.ChatLinkService;
import backend.academy.scrapper.service.ChatService;
import backend.academy.scrapper.service.FilterService;
import backend.academy.scrapper.service.LinkService;
import backend.academy.scrapper.service.TagService;
import backend.academy.scrapper.service.impl.OrmChatLinkService;
import backend.academy.scrapper.service.impl.SqlChatLinkService;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class ChatLinkServiceConfig {
    @Bean
    @ConditionalOnProperty(name = "app.access-type", havingValue = "ORM", matchIfMissing = true)
    public ChatLinkService ormChatLinkService(
        ChatLinkRepository chatLinkRepository,
        ChatRepository chatRepository,
        ChatTagRepository chatTagRepository,
        LinkService linkService,
        TagService tagService,
        FilterService filterService,
        ChatService chatService
    ) {
        return new OrmChatLinkService(
            chatLinkRepository,
            chatRepository,
            chatTagRepository,
            linkService,
            tagService,
            filterService,
            chatService
        );
    }

    @Bean
    @ConditionalOnProperty(name = "app.access-type", havingValue = "SQL")
    public ChatLinkService sqlChatLinkService(
        LinkRepository sqlLinkRepository,
        LinkService linkService,
        TagService tagService,
        FilterService filterService,
        ChatService chatService
    ) {
        return new SqlChatLinkService(
            sqlLinkRepository,
            linkService,
            tagService,
            filterService,
            chatService
        );
    }
} 