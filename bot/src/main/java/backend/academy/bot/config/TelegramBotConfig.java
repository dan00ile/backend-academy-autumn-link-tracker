package backend.academy.bot.config;

import com.pengrad.telegrambot.TelegramBot;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class TelegramBotConfig {
    @Bean
    public TelegramBot telegramBot(BotConfig botConfig) {
        String token = botConfig.telegramToken();
        if (token == null || token.trim().isEmpty() || token.equals("MISSING_TOKEN")) {
            throw new IllegalArgumentException("TELEGRAM_TOKEN не установлен или пуст.");
        }
        return new TelegramBot(token);
    }
}
