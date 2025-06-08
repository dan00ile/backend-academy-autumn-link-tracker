package backend.academy.bot.config;

import com.pengrad.telegrambot.TelegramBot;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class TelegramBotConfig {
    @Bean
    public TelegramBot telegramBot(BotConfig botConfig) {
        String token = botConfig.telegramToken();
        if (token == null || token.trim().isEmpty() || token.equals("MISSING_TOKEN")) {
            throw new IllegalArgumentException(
                "TELEGRAM_TOKEN не установлен или пуст. " +
                "Установите переменную окружения TELEGRAM_TOKEN с валидным токеном Telegram бота. " +
                "См. TELEGRAM_BOT_SETUP.md для инструкций."
            );
        }
        return new TelegramBot(token);
    }
}
