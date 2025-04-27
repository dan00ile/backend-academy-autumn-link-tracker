package backend.academy.scrapper.repository.impl.orm;

import backend.academy.scrapper.entity.Chat;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ChatRepository extends JpaRepository<Chat, Long> {
}
