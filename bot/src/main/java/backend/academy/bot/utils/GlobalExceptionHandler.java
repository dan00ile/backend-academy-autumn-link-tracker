package backend.academy.bot.utils;

import backend.academy.bot.exception.InvalidLinkException;
import backend.academy.bot.exception.NoResponceException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;

@ControllerAdvice
@Slf4j
public class GlobalExceptionHandler {
    @ExceptionHandler(InvalidLinkException.class)
    public ResponseEntity<String> handleInvalidLinkException(InvalidLinkException ex) {
        log.error("InvalidLinkException: {}", ex.getMessage());
        return ResponseEntity.badRequest().body(ex.getMessage());
    }

    @ExceptionHandler(NoResponceException.class)
    public ResponseEntity<String> handleNoResponceException(NoResponceException ex) {
        log.error("NoResponceException: {}", ex.getMessage());
        return ResponseEntity.internalServerError().body(ex.getMessage());
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<String> handleGeneralException(Exception ex) {
        log.error("Unexpected error: {}", ex.getMessage());
        return ResponseEntity.internalServerError().body("Internal server error");
    }
}
