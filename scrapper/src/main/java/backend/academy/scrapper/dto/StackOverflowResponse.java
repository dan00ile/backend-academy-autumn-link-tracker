package backend.academy.scrapper.dto;

import java.util.List;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class StackOverflowResponse {
    private List<StackOverflowQuestion> items;
}
