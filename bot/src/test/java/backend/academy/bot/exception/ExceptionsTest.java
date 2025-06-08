package backend.academy.bot.exception;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;

class ExceptionsTest {

    @Test
    void invalidLinkException_Constructor_StoresMessage() {
        String message = "Некорректная ссылка";
        InvalidLinkException exception = new InvalidLinkException(message);

        assertEquals(message, exception.getMessage());
        assertNull(exception.getCause());
    }

    @Test
    void invalidLinkException_EmptyMessage_StoresEmptyMessage() {
        String message = "";
        InvalidLinkException exception = new InvalidLinkException(message);

        assertEquals(message, exception.getMessage());
    }

    @Test
    void invalidLinkException_NullMessage_StoresNullMessage() {
        InvalidLinkException exception = new InvalidLinkException(null);

        assertNull(exception.getMessage());
    }

    @Test
    void noResponceException_Constructor_StoresMessage() {
        String message = "Нет ответа от сервера";
        NoResponceException exception = new NoResponceException(message);

        assertEquals(message, exception.getMessage());
        assertNull(exception.getCause());
    }

    @Test
    void noResponceException_EmptyMessage_StoresEmptyMessage() {
        String message = "";
        NoResponceException exception = new NoResponceException(message);

        assertEquals(message, exception.getMessage());
    }

    @Test
    void noResponceException_NullMessage_StoresNullMessage() {
        NoResponceException exception = new NoResponceException(null);

        assertNull(exception.getMessage());
    }

    @Test
    void tagAlreadyExistsException_Constructor_StoresMessage() {
        String message = "Тег уже существует";
        TagAlreadyExistsException exception = new TagAlreadyExistsException(message);

        assertEquals(message, exception.getMessage());
        assertNull(exception.getCause());
    }

    @Test
    void tagNotFoundException_Constructor_StoresMessage() {
        String message = "Тег не найден";
        TagNotFoundException exception = new TagNotFoundException(message);

        assertEquals(message, exception.getMessage());
        assertNull(exception.getCause());
    }

    @Test
    void allExceptions_AreRuntimeExceptions() {
        InvalidLinkException invalidLinkException = new InvalidLinkException("test");
        NoResponceException noResponceException = new NoResponceException("test");
        TagAlreadyExistsException tagAlreadyExistsException = new TagAlreadyExistsException("test");
        TagNotFoundException tagNotFoundException = new TagNotFoundException("test");

        assertInstanceOf(RuntimeException.class, invalidLinkException);
        assertInstanceOf(RuntimeException.class, noResponceException);
        assertInstanceOf(RuntimeException.class, tagAlreadyExistsException);
        assertInstanceOf(RuntimeException.class, tagNotFoundException);
    }

    @Test
    void exceptions_CanBeThrown() {
        assertThrows(InvalidLinkException.class, () -> {
            throw new InvalidLinkException("Тест");
        });

        assertThrows(NoResponceException.class, () -> {
            throw new NoResponceException("Тест");
        });

        assertThrows(TagAlreadyExistsException.class, () -> {
            throw new TagAlreadyExistsException("Тест");
        });

        assertThrows(TagNotFoundException.class, () -> {
            throw new TagNotFoundException("Тест");
        });
    }

    @Test
    void exceptions_WithLongMessages_StoreCorrectly() {
        String longMessage = "Очень длинное сообщение об ошибке которое содержит много информации " +
                           "о том что произошло и как это исправить и почему это случилось";

        InvalidLinkException exception = new InvalidLinkException(longMessage);
        assertEquals(longMessage, exception.getMessage());
    }
}
