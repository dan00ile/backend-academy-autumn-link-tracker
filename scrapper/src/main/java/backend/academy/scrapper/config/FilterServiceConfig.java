package backend.academy.scrapper.config;

import backend.academy.scrapper.repository.LinkRepository;
import backend.academy.scrapper.repository.impl.orm.FilterRepository;
import backend.academy.scrapper.service.FilterService;
import backend.academy.scrapper.service.impl.OrmFilterService;
import backend.academy.scrapper.service.impl.SqlFilterService;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class FilterServiceConfig {
    @Bean
    @ConditionalOnProperty(name = "app.access-type", havingValue = "ORM", matchIfMissing = true)
    public FilterService ormFilterService(FilterRepository filterRepository) {
        return new OrmFilterService(filterRepository);
    }

    @Bean
    @ConditionalOnProperty(name = "app.access-type", havingValue = "SQL")
    public FilterService sqlFilterService(LinkRepository sqlLinkRepository) {
        return new SqlFilterService(sqlLinkRepository);
    }
} 