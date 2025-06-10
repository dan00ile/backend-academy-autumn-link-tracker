package backend.academy.scrapper.controller;

import backend.academy.scrapper.service.UserFilterService;
import java.util.List;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@Slf4j
@RestController
@RequestMapping("/scrapper/api/v1/user-filters")
@RequiredArgsConstructor
public class UserFilterController {
    
    private final UserFilterService userFilterService;
    
    @PostMapping("/{chatId}/username")
    public ResponseEntity<Void> addUsernameFilter(
            @PathVariable Long chatId,
            @RequestParam String username) {
        userFilterService.addUsernameFilter(chatId, username);
        return ResponseEntity.ok().build();
    }
    
    @DeleteMapping("/{chatId}/username")
    public ResponseEntity<Void> removeUsernameFilter(
            @PathVariable Long chatId,
            @RequestParam String username) {
        userFilterService.removeUsernameFilter(chatId, username);
        return ResponseEntity.ok().build();
    }
    
    @GetMapping("/{chatId}/username")
    public ResponseEntity<List<String>> getUsernameFilters(@PathVariable Long chatId) {
        List<String> filters = userFilterService.getUsernameFilters(chatId);
        return ResponseEntity.ok(filters);
    }
    
    @DeleteMapping("/{chatId}")
    public ResponseEntity<Void> clearAllFilters(@PathVariable Long chatId) {
        userFilterService.clearAllFilters(chatId);
        return ResponseEntity.ok().build();
    }
} 