package backend.academy.scrapper.repository.impl.orm;

import backend.academy.scrapper.entity.ChatLink;
import backend.academy.scrapper.entity.ChatLinkId;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface ChatLinkRepository extends JpaRepository<ChatLink, ChatLinkId> {
    @Query("SELECT cl FROM ChatLink cl " + "LEFT JOIN FETCH cl.tags "
            + "LEFT JOIN FETCH cl.filters "
            + "WHERE cl.chat.id = :chatId")
    List<ChatLink> findByChatId(@Param("chatId") Long chatId);

    List<ChatLink> findByLinkId(Long linkId);

    @Query("SELECT cl FROM ChatLink cl " + "LEFT JOIN FETCH cl.tags "
            + "LEFT JOIN FETCH cl.filters "
            + "WHERE cl.chat.id = :chatId AND cl.link.id = :linkId")
    Optional<ChatLink> findByChatIdAndLinkId(@Param("chatId") Long chatId, @Param("linkId") Long linkId);

    @Query("SELECT cl FROM ChatLink cl " + "LEFT JOIN FETCH cl.tags "
            + "LEFT JOIN FETCH cl.filters "
            + "WHERE cl.id.chatId = :chatId AND cl.id.linkId = :linkId")
    Optional<ChatLink> findByIdWithTags(@Param("chatId") Long chatId, @Param("linkId") Long linkId);
}
