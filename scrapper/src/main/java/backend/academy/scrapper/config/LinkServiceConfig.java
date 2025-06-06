package backend.academy.scrapper.config;

import backend.academy.scrapper.repository.impl.orm.LinkRepository;
import backend.academy.scrapper.service.LinkService;
import backend.academy.scrapper.service.impl.MyOrmLinkService;
import backend.academy.scrapper.service.impl.MySQLLinkService;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.jdbc.core.JdbcTemplate;

@Configuration
public class LinkServiceConfig {
    @Bean
    @ConditionalOnProperty(name = "app.access-type", havingValue = "ORM", matchIfMissing = true)
    public LinkService ormLinkService(LinkRepository linkRepository) {
        return new MyOrmLinkService(linkRepository);
    }

    @Bean
    @ConditionalOnProperty(name = "app.access-type", havingValue = "SQL")
    public LinkService sqlLinkService(
        backend.academy.scrapper.repository.LinkRepository sqlLinkRepository,
        JdbcTemplate jdbcTemplate
    ) {
        return new MySQLLinkService(sqlLinkRepository, jdbcTemplate);
    }
}
