package backend.academy.scrapper;

import org.junit.jupiter.api.BeforeEach;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.TestPropertySource;
import org.testcontainers.junit.jupiter.Testcontainers;

@SpringBootTest
@Testcontainers
@Import(ScrapperTestConfiguration.class)
@TestPropertySource(
        properties = {
            "spring.jpa.hibernate.ddl-auto=create-drop",
            "spring.liquibase.enabled=false",
            "spring.profiles.active=test",
            "spring.datasource.url=",
            "spring.datasource.driver-class-name=org.testcontainers.jdbc.ContainerDatabaseDriver"
        })
public abstract class BaseIntegrationTest {

    @Autowired
    protected JdbcTemplate jdbcTemplate;

    @BeforeEach
    void cleanupTestData() {
        jdbcTemplate.update("DELETE FROM chat_link_tags");
        jdbcTemplate.update("DELETE FROM chat_link_filters");
        jdbcTemplate.update("DELETE FROM chat_links");
        jdbcTemplate.update("DELETE FROM chat_tags");
        jdbcTemplate.update("DELETE FROM links");
        jdbcTemplate.update("DELETE FROM tags");
        jdbcTemplate.update("DELETE FROM filters");
        jdbcTemplate.update("DELETE FROM chats");
    }
}
