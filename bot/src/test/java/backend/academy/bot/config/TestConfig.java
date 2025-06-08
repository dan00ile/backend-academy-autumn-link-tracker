package backend.academy.bot.config;

import backend.academy.bot.client.ScrapperClient;
import com.pengrad.telegrambot.TelegramBot;
import org.mockito.Mockito;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Primary;

@TestConfiguration
public class TestConfig {
    @Bean
    @Primary
    public TelegramBot mockTelegramBot() {
        return Mockito.mock(TelegramBot.class);
    }

    @Bean
    @Primary
    public ScrapperClient mockScrapperClient() {
        return Mockito.mock(ScrapperClient.class);
    }
}
