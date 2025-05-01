package backend.academy.scrapper;

import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.ActiveProfiles;

@TestConfiguration
@Import(ScrapperApplication.class)
@ActiveProfiles("test")
public class TestApplication {
}
