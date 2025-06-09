package backend.academy.scrapper.repository;

import backend.academy.scrapper.entity.NotificationSettings;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

@Repository
public interface NotificationSettingsRepository extends JpaRepository<NotificationSettings, Long> {

    Optional<NotificationSettings> findByChatId(Long chatId);

    @Query("SELECT ns FROM NotificationSettings ns WHERE ns.notificationMode = 'batch'")
    List<NotificationSettings> findAllBatchModeSettings();
}
