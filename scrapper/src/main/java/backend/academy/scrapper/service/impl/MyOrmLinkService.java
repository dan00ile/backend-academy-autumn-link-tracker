package backend.academy.scrapper.service.impl;

import backend.academy.scrapper.entity.Link;
import backend.academy.scrapper.exception.LinkNotFoundException;
import backend.academy.scrapper.repository.impl.orm.LinkRepository;
import backend.academy.scrapper.service.LinkService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDateTime;
import java.util.List;

@RequiredArgsConstructor
public class MyOrmLinkService implements LinkService {
    private final LinkRepository linkRepository;

    @Override
    @Transactional
    public Link findOrCreateByUrl(String url, LocalDateTime lastUpdated) {
        return linkRepository.findByUrl(url)
            .orElseGet(() -> {
                Link newLink = new Link();
                newLink.url(url);
                newLink.lastUpdated(lastUpdated);
                return linkRepository.save(newLink);
            });
    }

    @Override
    public Link findByUrl(String url) {
        return linkRepository.findByUrl(url)
            .orElseThrow(() -> new LinkNotFoundException("Ссылка не найдена"));
    }

    @Override
    @Transactional
    public void updateLastUpdatedForLink(String url, LocalDateTime newLastUpdated) {
        Link link = findByUrl(url);
        link.lastUpdated(newLastUpdated);
        linkRepository.save(link);
    }

    @Override
    public List<Link> getAllLinks(int offset, int batchSize) {
        Pageable pageable = PageRequest.of(offset / batchSize, batchSize);
        return linkRepository.findAll(pageable).getContent();
    }
}
