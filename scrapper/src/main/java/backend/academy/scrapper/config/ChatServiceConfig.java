package backend.academy.scrapper.config;

import backend.academy.scrapper.repository.LinkRepository;
import backend.academy.scrapper.repository.impl.orm.ChatRepository;
import backend.academy.scrapper.repository.impl.orm.ChatLinkRepository;
import backend.academy.scrapper.repository.impl.orm.ChatTagRepository;
import backend.academy.scrapper.service.ChatService;
import backend.academy.scrapper.service.impl.OrmChatService;
import backend.academy.scrapper.service.impl.SqlChatService;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class ChatServiceConfig {
    @Bean
    @ConditionalOnProperty(name = "app.access-type", havingValue = "ORM", matchIfMissing = true)
    public ChatService ormChatService(
        ChatRepository chatRepository,
        ChatLinkRepository chatLinkRepository,
        ChatTagRepository chatTagRepository
    ) {
        return new OrmChatService(chatRepository, chatLinkRepository, chatTagRepository);
    }

    @Bean
    @ConditionalOnProperty(name = "app.access-type", havingValue = "SQL")
    public ChatService sqlChatService(LinkRepository sqlLinkRepository) {
        return new SqlChatService(sqlLinkRepository);
    }
} 