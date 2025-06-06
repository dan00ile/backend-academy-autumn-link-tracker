package backend.academy.scrapper.service.impl;

import backend.academy.scrapper.entity.Filter;
import backend.academy.scrapper.repository.LinkRepository;
import backend.academy.scrapper.service.FilterService;
import lombok.RequiredArgsConstructor;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;

@RequiredArgsConstructor
public class SqlFilterService implements FilterService {
    private final LinkRepository sqlLinkRepository;
    
    @Override
    @Transactional
    public Filter findOrCreateByName(String name) {
        return sqlLinkRepository.findOrCreateFilterByName(name);
    }

    @Override
    @Transactional
    public List<Filter> findOrCreateByNames(List<String> names) {
        return sqlLinkRepository.findOrCreateFiltersByNames(names);
    }
} 