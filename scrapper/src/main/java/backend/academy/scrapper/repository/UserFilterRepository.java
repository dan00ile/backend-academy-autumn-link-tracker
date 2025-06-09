package backend.academy.scrapper.repository;

import backend.academy.scrapper.entity.UserFilter;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface UserFilterRepository extends JpaRepository<UserFilter, Long> {
    @Query("SELECT uf.filterValue FROM UserFilter uf WHERE uf.chatId = :chatId AND uf.filterType = 'username'")
    List<String> findUsernameFiltersByChatId(@Param("chatId") Long chatId);

    boolean existsByChatIdAndFilterTypeAndFilterValue(Long chatId, String filterType, String filterValue);

    void deleteByChatIdAndFilterTypeAndFilterValue(Long chatId, String filterType, String filterValue);

    void deleteByChatId(Long chatId);
}
