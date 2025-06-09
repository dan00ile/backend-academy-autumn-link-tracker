package backend.academy.scrapper.service.impl;

import backend.academy.scrapper.entity.UserFilter;
import backend.academy.scrapper.repository.UserFilterRepository;
import backend.academy.scrapper.service.UserFilterService;
import java.time.LocalDateTime;
import java.util.List;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Service
@RequiredArgsConstructor
public class UserFilterServiceImpl implements UserFilterService {
    
    private static final String USERNAME_FILTER_TYPE = "username";
    
    private final UserFilterRepository userFilterRepository;
    
    @Override
    @Transactional
    public void addUsernameFilter(Long chatId, String username) {
        if (userFilterRepository.existsByChatIdAndFilterTypeAndFilterValue(chatId, USERNAME_FILTER_TYPE, username)) {
            log.info("Фильтр для пользователя {} уже существует для чата {}", username, chatId);
            return;
        }
        
        UserFilter filter = UserFilter.builder()
                .chatId(chatId)
                .filterType(USERNAME_FILTER_TYPE)
                .filterValue(username)
                .createdAt(LocalDateTime.now())
                .build();
                
        userFilterRepository.save(filter);
        log.info("Добавлен фильтр для пользователя {} в чат {}", username, chatId);
    }
    
    @Override
    @Transactional
    public void removeUsernameFilter(Long chatId, String username) {
        userFilterRepository.deleteByChatIdAndFilterTypeAndFilterValue(chatId, USERNAME_FILTER_TYPE, username);
        log.info("Удален фильтр для пользователя {} из чата {}", username, chatId);
    }
    
    @Override
    public List<String> getUsernameFilters(Long chatId) {
        return userFilterRepository.findUsernameFiltersByChatId(chatId);
    }
    
    @Override
    public boolean isUsernameFiltered(Long chatId, String username) {
        return userFilterRepository.existsByChatIdAndFilterTypeAndFilterValue(chatId, USERNAME_FILTER_TYPE, username);
    }
    
    @Override
    @Transactional
    public void clearAllFilters(Long chatId) {
        userFilterRepository.deleteByChatId(chatId);
        log.info("Очищены все фильтры для чата {}", chatId);
    }
} 