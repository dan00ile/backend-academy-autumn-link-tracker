package backend.academy.scrapper;

import backend.academy.scrapper.repository.impl.SqlLinkRepository;
import backend.academy.scrapper.repository.impl.mappers.SqlMapper;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Import;
import org.springframework.jdbc.core.JdbcTemplate;

@TestConfiguration
public class TestConfig {

    @Bean
    public SqlLinkRepository sqlLinkRepository(JdbcTemplate jdbcTemplate, SqlMapper sqlMapper) {
        return new SqlLinkRepository(jdbcTemplate, sqlMapper);
    }

    @Bean
    public SqlMapper sqlMapper() {
        return new SqlMapper();
    }
} 