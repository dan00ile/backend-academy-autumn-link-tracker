package backend.academy.scrapper.dto;

import java.util.List;
import jakarta.validation.constraints.NotNull;
import org.hibernate.validator.constraints.URL;


public record AddLinkRequest(@NotNull @URL String link, List<String> tags, List<String> filters) {}
