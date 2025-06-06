package backend.academy.scrapper.dto.stackOverflow;

import java.util.List;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class StackOverflowAnswerResponse {
    private List<StackOverflowAnswer> items;
}
