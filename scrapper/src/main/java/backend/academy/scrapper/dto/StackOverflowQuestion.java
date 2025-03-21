package backend.academy.scrapper.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class StackOverflowQuestion {
    @JsonProperty("last_activity_date")
    private int lastActivityDate;
}
