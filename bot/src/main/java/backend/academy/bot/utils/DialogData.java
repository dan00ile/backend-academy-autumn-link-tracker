package backend.academy.bot.utils;

import lombok.Getter;
import lombok.Setter;
import java.util.ArrayList;
import java.util.List;

@Getter
@Setter
public class DialogData {
    private DialogState state;
    private String link;
    private List<String> tags = new ArrayList<>();
    private List<String> filters = new ArrayList<>();

    public DialogData() {
        this.state = DialogState.NONE;
    }
}
