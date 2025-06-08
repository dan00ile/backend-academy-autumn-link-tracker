package backend.academy.scrapper;

import org.springframework.test.context.TestPropertySource;

@TestPropertySource(properties = "app.access-type=SQL")
public abstract class BaseSqlIntegrationTest extends BaseIntegrationTest {
} 