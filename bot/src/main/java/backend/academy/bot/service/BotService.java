package backend.academy.bot.service;

import backend.academy.bot.BotConfig;
import com.pengrad.telegrambot.TelegramBot;
import org.springframework.context.annotation.Bean;
import org.springframework.stereotype.Service;

@Service
public class BotService {
    BotConfig botConfig;

    @Bean
    public TelegramBot telegramBot() {
        return new TelegramBot(botConfig.telegramToken());
    }
}
