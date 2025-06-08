package backend.academy.scrapper;

import backend.academy.scrapper.repository.impl.SqlLinkRepository;
import backend.academy.scrapper.repository.impl.mappers.SqlMapper;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.context.annotation.Bean;
import org.springframework.jdbc.core.JdbcTemplate;
import org.testcontainers.containers.PostgreSQLContainer;

@TestConfiguration
public class ScrapperTestConfiguration {

    @Bean
    @ServiceConnection
    public PostgreSQLContainer<?> postgresContainer() {
        return new PostgreSQLContainer<>("postgres:17-alpine")
                .withDatabaseName("test_db")
                .withUsername("test")
                .withPassword("test");
    }

    @Bean
    public SqlLinkRepository sqlLinkRepository(JdbcTemplate jdbcTemplate, SqlMapper sqlMapper) {
        return new SqlLinkRepository(jdbcTemplate, sqlMapper);
    }

    @Bean
    public SqlMapper sqlMapper() {
        return new SqlMapper();
    }
}
