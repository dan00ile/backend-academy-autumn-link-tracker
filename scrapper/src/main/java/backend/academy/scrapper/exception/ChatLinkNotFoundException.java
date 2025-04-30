package backend.academy.scrapper.exception;

public class ChatLinkNotFoundException extends RuntimeException {
    public ChatLinkNotFoundException(String message) {
        super(message);
    }
} 