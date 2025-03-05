package backend.academy.scrapper.dto;

import jakarta.validation.constraints.NotNull;
import org.hibernate.validator.constraints.URL;

public record RemoveLinkRequest (@URL @NotNull String link) {
}
