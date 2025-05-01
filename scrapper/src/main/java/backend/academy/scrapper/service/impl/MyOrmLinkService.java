package backend.academy.scrapper.service.impl;

import backend.academy.scrapper.dto.LinkDTO;
import backend.academy.scrapper.dto.LinkResponse;
import backend.academy.scrapper.dto.ListLinksResponse;
import backend.academy.scrapper.entity.Chat;
import backend.academy.scrapper.entity.ChatLink;
import backend.academy.scrapper.entity.ChatLinkId;
import backend.academy.scrapper.entity.ChatTag;
import backend.academy.scrapper.entity.ChatTagId;
import backend.academy.scrapper.entity.Filter;
import backend.academy.scrapper.entity.Link;
import backend.academy.scrapper.entity.Tag;
import backend.academy.scrapper.exception.ChatNotFoundException;
import backend.academy.scrapper.exception.LinkAlreadyExistsException;
import backend.academy.scrapper.exception.LinkNotFoundException;
import backend.academy.scrapper.repository.impl.orm.ChatLinkRepository;
import backend.academy.scrapper.repository.impl.orm.ChatRepository;
import backend.academy.scrapper.repository.impl.orm.ChatTagRepository;
import backend.academy.scrapper.repository.impl.orm.FilterRepository;
import backend.academy.scrapper.repository.impl.orm.LinkRepository;
import backend.academy.scrapper.repository.impl.orm.TagRepository;
import backend.academy.scrapper.service.LinkService;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@RequiredArgsConstructor
public class MyOrmLinkService implements LinkService {
    private final LinkRepository linkRepository;
    private final ChatLinkRepository chatLinkRepository;
    private final ChatRepository chatRepository;
    private final FilterRepository filterRepository;
    private final TagRepository tagRepository;
    private final ChatTagRepository chatTagRepository;


    @Override
    public void addChat(long chatId) {
        Chat chat = new Chat();
        chat.id(chatId);
        chatRepository.save(chat);
    }

    @Override
    public void removeChat(long chatId) {
        Chat chat = chatRepository.findById(chatId)
        .orElseThrow(() -> new ChatNotFoundException("Чат не был найден"));
        chatRepository.delete(chat);
    }

    @Override
    public ListLinksResponse getListLinksResponse(long chatId) {
        List<ChatLink> chatLinks = chatLinkRepository.findByChatId(chatId);

        List<LinkResponse> linkResponses = chatLinks.stream()
            .map(chatLink -> new LinkResponse(chatLink.link().id(),
                chatLink.link().url(),
                chatLink.tags().stream().map(Tag::name).toList(),
                chatLink.filters().stream().map(Filter::name).toList()))
            .toList();
        return new ListLinksResponse(linkResponses, linkResponses.size());
    }

    @Override
    @Transactional
    public LinkResponse addLink(long chatId, LinkDTO link) {
        Chat chat = chatRepository.findById(chatId)
            .orElseThrow(() -> new ChatNotFoundException("Чат не был найден"));

        Link linkEntity = linkRepository.findByUrl(link.url())
            .orElseGet(() -> {
                Link newLink = new Link();
                newLink.url(link.url());
                newLink.lastUpdated(link.lastUpdated());
                return linkRepository.save(newLink);
            });

        Optional<ChatLink> existingChatLink = chatLinkRepository.findByChatIdAndLinkId(chatId, linkEntity.id());
        if (existingChatLink.isPresent()) {
            throw new LinkAlreadyExistsException("Ссылка уже добавлена");
        }

        ChatLink chatLink = new ChatLink();
        chatLink.id(new ChatLinkId());
        chatLink.chat(chat);
        chatLink.link(linkEntity);

        for (String tagName : link.tags()) {
            Tag tag = tagRepository.findByName(tagName)
                .orElseGet(() -> {
                    Tag newTag = new Tag();
                    newTag.name(tagName);
                    return tagRepository.save(newTag);
                });
            chatLink.tags().add(tag);

            if (chatTagRepository.findByChatIdAndTagId(chatId, tag.id()).isEmpty()) {
                ChatTag chatTag = new ChatTag();
                chatTag.id(new ChatTagId());
                chatTag.chat(chat);
                chatTag.tag(tag);
                chatTagRepository.save(chatTag);
            }
        }

        for (String filterName : link.filters()) {
            Filter filter = filterRepository.findByName(filterName)
                .orElseGet(() -> {
                    Filter newFilter = new Filter();
                    newFilter.name(filterName);
                    return filterRepository.save(newFilter);
                });
            chatLink.filters().add(filter);
        }

        chatLinkRepository.save(chatLink);

        return new LinkResponse(linkEntity.id(), linkEntity.url(), link.tags(), link.filters());
    }

    @Override
    @Transactional
    public LinkResponse removeLink(long chatId, String url) {
        Link link = linkRepository.findByUrl(url)
            .orElseThrow(() -> new LinkNotFoundException("Отсутствует ссылка для удаления"));

        ChatLink chatLink = chatLinkRepository.findByChatIdAndLinkId(chatId, link.id())
            .orElseThrow(() -> new LinkNotFoundException("Отсутствует ссылка для удаления"));

        chatLinkRepository.delete(chatLink);

        return new LinkResponse(link.id(), link.url(), List.of(), List.of());
    }

    @Override
    public List<Long> getChatIdsByLink(String url) {
        Link link = linkRepository.findByUrl(url)
            .orElseThrow(() -> new LinkNotFoundException("Ссылка не найдена"));

        List<ChatLink> chatLinks = chatLinkRepository.findByLinkId(link.id());

        return chatLinks.stream().map(chatLink -> chatLink.chat().id()).toList();
    }

    @Override
    public void updateLastUpdatedForLink(String url, LocalDateTime newLastUpdated) {
        Link link = linkRepository.findByUrl(url)
            .orElseThrow(() -> new LinkNotFoundException("Ссылка не найдена"));

        link.lastUpdated(newLastUpdated);
        linkRepository.save(link);
    }

    @Override
    public List<Link> getAllLinks(int offset, int batchSize) {
        Pageable pageable = PageRequest.of(offset / batchSize, batchSize);

        return linkRepository.findAll(pageable).getContent();
    }
}
