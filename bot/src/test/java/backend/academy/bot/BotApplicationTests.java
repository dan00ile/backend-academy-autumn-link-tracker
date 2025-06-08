package backend.academy.bot;

import static org.junit.jupiter.api.Assertions.assertNotNull;

import backend.academy.bot.config.TestConfig;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.ApplicationContext;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.ActiveProfiles;

@SpringBootTest
@Import(TestConfig.class)
@ActiveProfiles("test")
class BotApplicationTests {

    @Autowired
    private ApplicationContext applicationContext;

    @Test
    void contextLoads() {
        assertNotNull(applicationContext, "Контекст приложения должен быть загружен");
    }

    @Test
    void applicationStartsSuccessfully() {
        assertNotNull(applicationContext.getBean("botService"), "BotService должен быть в контексте");
        assertNotNull(applicationContext.getBean("messageSender"), "MessageSender должен быть в контексте");
        assertNotNull(applicationContext.getBean("commandHandler"), "CommandHandler должен быть в контексте");
        assertNotNull(applicationContext.getBean("dialogHandler"), "DialogHandler должен быть в контексте");
    }
}
