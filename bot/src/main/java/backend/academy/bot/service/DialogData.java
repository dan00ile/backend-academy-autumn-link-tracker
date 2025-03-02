package backend.academy.bot.service;

import java.util.ArrayList;
import java.util.List;

class DialogData {
    DialogState state;
    String link;
    List<String> tags = new ArrayList<>();
    List<String> filters = new ArrayList<>();

    public DialogData() {
        this.state = DialogState.NONE;
    }
}
