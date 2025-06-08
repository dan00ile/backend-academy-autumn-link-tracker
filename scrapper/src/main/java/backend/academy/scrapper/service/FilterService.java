package backend.academy.scrapper.service;

import backend.academy.scrapper.entity.Filter;
import java.util.List;

public interface FilterService {
    Filter findOrCreateByName(String name);

    List<Filter> findOrCreateByNames(List<String> names);
}
