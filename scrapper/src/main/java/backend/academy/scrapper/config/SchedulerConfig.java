package backend.academy.scrapper.config;

import java.util.concurrent.Executor;
import java.util.concurrent.Executors;
import java.util.concurrent.ThreadPoolExecutor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.AsyncConfigurer;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;

@Configuration
@EnableAsync
@Slf4j
public class SchedulerConfig implements AsyncConfigurer {

    @Bean(name = "linkProcessingExecutor")
    public Executor linkProcessingExecutor(ScrapperConfig scrapperConfig) {
        ThreadPoolTaskExecutor executor = new ThreadPoolTaskExecutor();
        int threadCount = scrapperConfig.scheduler().threadCount();

        executor.setCorePoolSize(threadCount);
        executor.setMaxPoolSize(threadCount);
        executor.setQueueCapacity(scrapperConfig.scheduler().queueCapacity());
        executor.setThreadNamePrefix("LinkProcessor-");
        executor.setWaitForTasksToCompleteOnShutdown(true);
        executor.setAwaitTerminationSeconds(60);

        executor.setRejectedExecutionHandler(new ThreadPoolExecutor.CallerRunsPolicy());

        executor.initialize();

        log.info("Инициализирован пул потоков для обработки ссылок с {} потоками", threadCount);

        return executor;
    }
}
