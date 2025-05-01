package backend.academy.scrapper.config;

import backend.academy.scrapper.repository.impl.SqlTagRepository;
import backend.academy.scrapper.repository.impl.orm.ChatLinkRepository;
import backend.academy.scrapper.repository.impl.orm.ChatRepository;
import backend.academy.scrapper.repository.impl.orm.ChatTagRepository;
import backend.academy.scrapper.repository.impl.orm.TagRepository;
import backend.academy.scrapper.service.TagService;
import backend.academy.scrapper.service.impl.OrmTagService;
import backend.academy.scrapper.service.impl.SqlTagService;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
@RequiredArgsConstructor
public class TagServiceConfig {
    @Bean
    @ConditionalOnProperty(name = "app.access-type", havingValue = "ORM", matchIfMissing = true)
    public TagService ormTagService(
        ChatLinkRepository chatLinkRepository,
        ChatRepository chatRepository,
        TagRepository tagRepository,
        ChatTagRepository chatTagRepository) {
        return new OrmTagService(tagRepository,
            chatRepository,
            chatLinkRepository,
            chatTagRepository);
    }

    @Bean
    @ConditionalOnProperty(name = "app.access-type", havingValue = "SQL")
    public TagService sqlTagService(SqlTagRepository sqlTagRepository) {
        return new SqlTagService(sqlTagRepository);
    }
}
