package backend.academy.scrapper.service.impl;

import backend.academy.scrapper.repository.LinkRepository;
import backend.academy.scrapper.service.ChatService;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public class SqlChatService implements ChatService {
    private final LinkRepository sqlLinkRepository;

    @Override
    public void addChat(long chatId) {
        sqlLinkRepository.addChat(chatId);
    }

    @Override
    public void removeChat(long chatId) {
        sqlLinkRepository.removeChat(chatId);
    }

    @Override
    public boolean chatExists(long chatId) {
        return sqlLinkRepository.chatExists(chatId);
    }
} 