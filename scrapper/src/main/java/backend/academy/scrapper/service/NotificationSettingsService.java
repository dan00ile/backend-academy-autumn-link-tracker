package backend.academy.scrapper.service;

import backend.academy.scrapper.entity.NotificationSettings;
import java.time.LocalTime;
import java.util.List;

public interface NotificationSettingsService {
    NotificationSettings getNotificationSettings(Long chatId);
    
    void setNotificationMode(Long chatId, String mode);
    
    void setBatchTime(Long chatId, LocalTime batchTime);
    
    void setTimezone(Long chatId, String timezone);
    
    List<NotificationSettings> getAllBatchModeSettings();
    
    boolean isImmediateMode(Long chatId);
} 