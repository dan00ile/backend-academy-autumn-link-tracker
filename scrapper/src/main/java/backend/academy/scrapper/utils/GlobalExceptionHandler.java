package backend.academy.scrapper.utils;

import backend.academy.scrapper.dto.ApiErrorResponse;
import backend.academy.scrapper.exception.ChatNotFoundException;
import backend.academy.scrapper.exception.InvalidLinkException;
import backend.academy.scrapper.exception.LinkAlreadyExistsException;
import backend.academy.scrapper.exception.LinkNotFoundException;
import backend.academy.scrapper.exception.NoResponceException;
import jakarta.validation.ConstraintViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import java.util.Arrays;
import java.util.List;

@ControllerAdvice
public class GlobalExceptionHandler {
    @ExceptionHandler({
        MethodArgumentNotValidException.class,
        MethodArgumentTypeMismatchException.class,
        ConstraintViolationException.class
    })
    public ResponseEntity<ApiErrorResponse> handleValidationExceptions(Exception ex) {
        ApiErrorResponse error = new ApiErrorResponse(
            "Некорректные параметры запроса",
            "400",
            ex.getClass().getSimpleName(),
            ex.getMessage(),
            getStackTrace(ex)
        );
        return new ResponseEntity<>(error, HttpStatus.BAD_REQUEST);
    }

    @ExceptionHandler({
        InvalidLinkException.class,
        LinkAlreadyExistsException.class
    })
    public ResponseEntity<ApiErrorResponse> handleBadRequestExceptions(RuntimeException ex) {
        ApiErrorResponse error = new ApiErrorResponse(
            ex.getMessage(),
            "400",
            ex.getClass().getSimpleName(),
            ex.getMessage(),
            getStackTrace(ex)
        );
        return new ResponseEntity<>(error, HttpStatus.BAD_REQUEST);
    }

    @ExceptionHandler(NoResponceException.class)
    public ResponseEntity<ApiErrorResponse> handleNoResponseException(NoResponceException ex) {
        ApiErrorResponse error = new ApiErrorResponse(
            "Сервер недоступен",
            "503",
            ex.getClass().getSimpleName(),
            ex.getMessage(),
            getStackTrace(ex)
        );
        return new ResponseEntity<>(error, HttpStatus.SERVICE_UNAVAILABLE);
    }

    @ExceptionHandler(LinkNotFoundException.class)
    public ResponseEntity<ApiErrorResponse> handleNotFoundException(RuntimeException ex) {
        ApiErrorResponse error = new ApiErrorResponse(
            ex.getMessage(),
            "404",
            ex.getClass().getSimpleName(),
            ex.getMessage(),
            getStackTrace(ex)
        );
        return new ResponseEntity<>(error, HttpStatus.NOT_FOUND);
    }

    @ExceptionHandler(ChatNotFoundException.class)
    public ResponseEntity<ApiErrorResponse> handleChatNotFoundException(ChatNotFoundException ex) {
        ApiErrorResponse error = new ApiErrorResponse(
            ex.getMessage(),
            "404",
            ex.getClass().getSimpleName(),
            ex.getMessage(),
            getStackTrace(ex)
        );
        return new ResponseEntity<>(error, HttpStatus.NOT_FOUND);
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ApiErrorResponse> handleGeneralException(Exception ex) {
        ApiErrorResponse error = new ApiErrorResponse(
            "Внутренняя ошибка сервера",
            "500",
            ex.getClass().getSimpleName(),
            ex.getMessage(),
            getStackTrace(ex)
        );
        return new ResponseEntity<>(error, HttpStatus.INTERNAL_SERVER_ERROR);
    }

    private List<String> getStackTrace(Exception ex) {
        return Arrays.stream(ex.getStackTrace())
            .map(StackTraceElement::toString)
            .toList();
    }
}
