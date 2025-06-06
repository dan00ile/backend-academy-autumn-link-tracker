package backend.academy.scrapper.service.impl;

import backend.academy.scrapper.entity.Filter;
import backend.academy.scrapper.repository.impl.orm.FilterRepository;
import backend.academy.scrapper.service.FilterService;
import lombok.RequiredArgsConstructor;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;
import java.util.stream.Collectors;

@RequiredArgsConstructor
public class OrmFilterService implements FilterService {
    private final FilterRepository filterRepository;

    @Override
    @Transactional
    public Filter findOrCreateByName(String name) {
        return filterRepository.findByName(name)
            .orElseGet(() -> {
                Filter newFilter = new Filter();
                newFilter.name(name);
                return filterRepository.save(newFilter);
            });
    }

    @Override
    @Transactional
    public List<Filter> findOrCreateByNames(List<String> names) {
        return names.stream()
            .map(this::findOrCreateByName)
            .collect(Collectors.toList());
    }
} 