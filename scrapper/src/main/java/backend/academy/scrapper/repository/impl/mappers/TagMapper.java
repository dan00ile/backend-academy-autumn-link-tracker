package backend.academy.scrapper.repository.impl.mappers;

import backend.academy.scrapper.dto.TagDTO;
import java.sql.ResultSet;
import java.sql.SQLException;
import org.springframework.stereotype.Component;

@Component
public class TagMapper {
    public TagDTO tag(ResultSet rs, int rowNum) throws SQLException {
        long id = rs.getLong("id");
        String name = rs.getString("name");

        return new TagDTO(id, name);
    }
}
