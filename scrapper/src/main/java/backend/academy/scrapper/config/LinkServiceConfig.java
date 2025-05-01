package backend.academy.scrapper.config;

import backend.academy.scrapper.repository.impl.orm.ChatLinkRepository;
import backend.academy.scrapper.repository.impl.orm.ChatRepository;
import backend.academy.scrapper.repository.impl.orm.ChatTagRepository;
import backend.academy.scrapper.repository.impl.orm.FilterRepository;
import backend.academy.scrapper.repository.impl.orm.LinkRepository;
import backend.academy.scrapper.repository.impl.orm.TagRepository;
import backend.academy.scrapper.service.LinkService;
import backend.academy.scrapper.service.impl.MyOrmLinkService;
import backend.academy.scrapper.service.impl.MySQLLinkService;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class LinkServiceConfig {
    @Bean
    @ConditionalOnProperty(name = "app.access-type", havingValue = "ORM", matchIfMissing = true)
    public LinkService ormLinkService(
        LinkRepository linkRepository,
        ChatLinkRepository chatLinkRepository,
        ChatRepository chatRepository,
        FilterRepository filterRepository,
        TagRepository tagRepository,
        ChatTagRepository chatTagRepository
    ) {
        return new MyOrmLinkService(
            linkRepository,
            chatLinkRepository,
            chatRepository,
            filterRepository,
            tagRepository,
            chatTagRepository
        );
    }

    @Bean
    @ConditionalOnProperty(name = "app.access-type", havingValue = "SQL")
    public LinkService sqlLinkService(backend.academy.scrapper.repository.LinkRepository sqlLinkRepository) {
        return new MySQLLinkService(sqlLinkRepository);
    }
}
