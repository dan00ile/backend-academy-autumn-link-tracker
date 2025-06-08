package backend.academy.scrapper.repository.impl.orm;

import backend.academy.scrapper.entity.ChatTag;
import backend.academy.scrapper.entity.ChatTagId;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface ChatTagRepository extends JpaRepository<ChatTag, ChatTagId> {
    List<ChatTag> findByChatId(Long chatId);

    List<ChatTag> findByTagId(Long tagId);

    Optional<ChatTag> findByChatIdAndTagId(Long chatId, Long tagId);

    void deleteByChatIdAndTagId(Long chatId, Long tagId);
}
