package backend.academy.scrapper.sheduler;

import backend.academy.scrapper.service.BatchNotificationService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class BatchNotificationScheduler {

    private final BatchNotificationService batchNotificationService;

    @Scheduled(fixedRate = 60000)
    public void sendScheduledBatches() {
        try {
            log.debug("Проверка запланированных дайджестов");
            batchNotificationService.sendScheduledBatches();
        } catch (Exception e) {
            log.error("Ошибка при отправке запланированных дайджестов", e);
        }
    }
}
