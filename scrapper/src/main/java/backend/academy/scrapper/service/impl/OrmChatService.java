package backend.academy.scrapper.service.impl;

import backend.academy.scrapper.entity.Chat;
import backend.academy.scrapper.exception.ChatNotFoundException;
import backend.academy.scrapper.repository.impl.orm.ChatRepository;
import backend.academy.scrapper.repository.impl.orm.ChatLinkRepository;
import backend.academy.scrapper.repository.impl.orm.ChatTagRepository;
import backend.academy.scrapper.service.ChatService;
import lombok.RequiredArgsConstructor;
import org.springframework.transaction.annotation.Transactional;

@RequiredArgsConstructor
public class OrmChatService implements ChatService {
    private final ChatRepository chatRepository;
    private final ChatLinkRepository chatLinkRepository;
    private final ChatTagRepository chatTagRepository;

    @Override
    @Transactional
    public void addChat(long chatId) {
        Chat chat = new Chat();
        chat.id(chatId);
        chatRepository.save(chat);
    }

    @Override
    @Transactional
    public void removeChat(long chatId) {
        Chat chat = chatRepository.findById(chatId)
            .orElseThrow(() -> new ChatNotFoundException("Чат не был найден"));
        
        chatLinkRepository.deleteAll(chatLinkRepository.findByChatId(chatId));
        chatTagRepository.deleteAll(chatTagRepository.findByChatId(chatId));
        
        chatRepository.delete(chat);
    }

    @Override
    public boolean chatExists(long chatId) {
        return chatRepository.findById(chatId).isPresent();
    }
} 