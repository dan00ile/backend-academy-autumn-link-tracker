package backend.academy.scrapper;

import org.springframework.test.context.TestPropertySource;

@TestPropertySource(properties = "app.access-type=ORM")
public abstract class BaseOrmIntegrationTest extends BaseIntegrationTest {
} 