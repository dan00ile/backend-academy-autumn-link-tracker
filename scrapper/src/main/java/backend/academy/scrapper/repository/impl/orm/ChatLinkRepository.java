package backend.academy.scrapper.repository.impl.orm;

import backend.academy.scrapper.entity.ChatLink;
import backend.academy.scrapper.entity.ChatLinkId;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

@Repository
public interface ChatLinkRepository extends JpaRepository<ChatLink, ChatLinkId> {
    @Query("SELECT cl FROM ChatLink cl " +
        "LEFT JOIN FETCH cl.tags " +
        "LEFT JOIN FETCH cl.filters " +
        "WHERE cl.chat.id = :chatId")
    List<ChatLink> findByChatId(@Param("chatId") Long chatId);
    List<ChatLink> findByLinkId(Long linkId);
    Optional<ChatLink> findByChatIdAndLinkId(Long chatId, Long linkId);
}
