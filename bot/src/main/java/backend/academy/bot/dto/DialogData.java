package backend.academy.bot.dto;

import java.util.ArrayList;
import java.util.List;

import backend.academy.bot.utils.DialogState;
import lombok.Getter;
import lombok.Setter;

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
