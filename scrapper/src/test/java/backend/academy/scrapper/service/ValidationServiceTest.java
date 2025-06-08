package backend.academy.scrapper.service;

import backend.academy.scrapper.exception.InvalidLinkException;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validator;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Collections;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ValidationServiceTest {

    @Mock
    private Validator validator;

    @Mock
    private ConstraintViolation<TestObject> violation1;

    @Mock
    private ConstraintViolation<TestObject> violation2;

    private ValidationService validationService;

    @BeforeEach
    void setUp() {
        validationService = new ValidationService(validator);
    }

    @Test
    void validateAndThrow_ShouldNotThrow_WhenObjectIsValid() {
        TestObject validObject = new TestObject("valid", "value");
        when(validator.validate(validObject)).thenReturn(Collections.emptySet());

        validationService.validateAndThrow(validObject);

        verify(validator).validate(validObject);
    }

    @Test
    void validateAndThrow_ShouldThrowException_WhenObjectIsInvalid() {
        TestObject invalidObject = new TestObject(null, "");
        when(violation1.getMessage()).thenReturn("Поле name не может быть null");
        when(violation2.getMessage()).thenReturn("Поле value не может быть пустым");
        
        Set<ConstraintViolation<TestObject>> violations = Set.of(violation1, violation2);
        when(validator.validate(invalidObject)).thenReturn(violations);

        assertThatThrownBy(() -> validationService.validateAndThrow(invalidObject))
            .isInstanceOf(InvalidLinkException.class)
            .hasMessageContaining("Поле name не может быть null")
            .hasMessageContaining("Поле value не может быть пустым");

        verify(validator).validate(invalidObject);
    }

    @Test
    void validateAndThrow_ShouldThrowExceptionWithSingleMessage_WhenOneViolation() {
        TestObject invalidObject = new TestObject(null, "valid");
        when(violation1.getMessage()).thenReturn("Поле name не может быть null");
        
        Set<ConstraintViolation<TestObject>> violations = Set.of(violation1);
        when(validator.validate(invalidObject)).thenReturn(violations);

        assertThatThrownBy(() -> validationService.validateAndThrow(invalidObject))
            .isInstanceOf(InvalidLinkException.class)
            .hasMessage("Поле name не может быть null");

        verify(validator).validate(invalidObject);
    }

    @Test
    void isValid_ShouldReturnTrue_WhenObjectIsValid() {
        TestObject validObject = new TestObject("valid", "value");
        when(validator.validate(validObject)).thenReturn(Collections.emptySet());

        boolean result = validationService.isValid(validObject);

        assertThat(result).isTrue();
        verify(validator).validate(validObject);
    }

    @Test
    void isValid_ShouldReturnFalse_WhenObjectIsInvalid() {
        TestObject invalidObject = new TestObject(null, "");
        Set<ConstraintViolation<TestObject>> violations = Set.of(violation1);
        when(validator.validate(invalidObject)).thenReturn(violations);

        boolean result = validationService.isValid(invalidObject);

        assertThat(result).isFalse();
        verify(validator).validate(invalidObject);
    }

    private static class TestObject {
        @NotNull
        private final String name;
        
        @NotEmpty
        private final String value;

        public TestObject(String name, String value) {
            this.name = name;
            this.value = value;
        }

        public String getName() {
            return name;
        }

        public String getValue() {
            return value;
        }
    }
} 