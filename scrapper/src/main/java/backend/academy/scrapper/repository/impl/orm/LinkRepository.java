package backend.academy.scrapper.repository.impl.orm;

import backend.academy.scrapper.entity.Link;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface LinkRepository extends JpaRepository<Link, Long> {
    Optional<Link> findByUrl(String url);
}
