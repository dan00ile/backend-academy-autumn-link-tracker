package backend.academy.scrapper.service;

public interface ChatService {
    void addChat(long chatId);

    void removeChat(long chatId);

    boolean chatExists(long chatId);
}
