package backend.academy.scrapper.repository.impl.orm;

import backend.academy.scrapper.entity.Filter;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface FilterRepository extends JpaRepository<Filter, Long> {
    Optional<Filter> findByName(String name);
}
