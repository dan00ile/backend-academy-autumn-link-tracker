package backend.academy.scrapper.exception;

public class NoResponceException extends RuntimeException {
    public NoResponceException(String message) {
        super(message);
    }
}
