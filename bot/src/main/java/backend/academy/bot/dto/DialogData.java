package backend.academy.bot.dto;

import backend.academy.bot.utils.DialogState;
import java.util.ArrayList;
import java.util.List;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class DialogData {
    private DialogState state;
    private String link;
    private List<String> tags = new ArrayList<>();
    private List<String> filters = new ArrayList<>();
    
    // Поля для работы с тегами
    private String tagName;
    private Long tagId;
    private Long linkId;

    public DialogData() {
        this.state = DialogState.NONE;
    }
    
    public DialogData state(DialogState state) {
        this.state = state;
        return this;
    }
    
    public DialogData link(String link) {
        this.link = link;
        return this;
    }
    
    public DialogData tags(List<String> tags) {
        this.tags = tags;
        return this;
    }
    
    public DialogData filters(List<String> filters) {
        this.filters = filters;
        return this;
    }
    
    public DialogData tagName(String tagName) {
        this.tagName = tagName;
        return this;
    }
    
    public DialogData tagId(Long tagId) {
        this.tagId = tagId;
        return this;
    }
    
    public DialogData linkId(Long linkId) {
        this.linkId = linkId;
        return this;
    }
}
