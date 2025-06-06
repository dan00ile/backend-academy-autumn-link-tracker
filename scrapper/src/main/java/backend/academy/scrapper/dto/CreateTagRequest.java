package backend.academy.scrapper.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.validator.constraints.Length;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class CreateTagRequest {
    @NotBlank(message = "Имя тэга не может быть пустым")
    @Length(min = 3, max = 20, message = "Имя тэга должно быть от 3 до 20 символов")
    private String name;
}
