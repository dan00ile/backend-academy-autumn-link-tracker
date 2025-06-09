package backend.academy.scrapper.service;

import java.util.List;

public interface UserFilterService {
    void addUsernameFilter(Long chatId, String username);
    
    void removeUsernameFilter(Long chatId, String username);
    
    List<String> getUsernameFilters(Long chatId);
    
    boolean isUsernameFiltered(Long chatId, String username);
    
    void clearAllFilters(Long chatId);
} 