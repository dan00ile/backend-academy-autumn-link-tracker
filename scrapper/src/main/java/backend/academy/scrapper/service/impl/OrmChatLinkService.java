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
import backend.academy.scrapper.service.ChatLinkService;
import backend.academy.scrapper.service.FilterService;
import backend.academy.scrapper.service.LinkService;
import backend.academy.scrapper.service.TagService;
import jakarta.transaction.Transactional;
import java.util.List;
import java.util.Optional;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public class OrmChatLinkService implements ChatLinkService {
    private final ChatLinkRepository chatLinkRepository;
    private final ChatRepository chatRepository;
    private final ChatTagRepository chatTagRepository;
    private final LinkService linkService;
    private final TagService tagService;
    private final FilterService filterService;

    @Override
    public ListLinksResponse getListLinksResponse(long chatId) {
        List<ChatLink> chatLinks = chatLinkRepository.findByChatId(chatId);

        List<LinkResponse> linkResponses = chatLinks.stream()
                .map(chatLink -> new LinkResponse(
                        chatLink.link().id(),
                        chatLink.link().url(),
                        chatLink.tags().stream().map(Tag::name).toList(),
                        chatLink.filters().stream().map(Filter::name).toList()))
                .toList();
        return new ListLinksResponse(linkResponses, linkResponses.size());
    }

    @Override
    @Transactional
    public LinkResponse addLink(long chatId, LinkDTO linkDto) {
        Chat chat = chatRepository.findById(chatId).orElseThrow(() -> new ChatNotFoundException("Чат не был найден"));

        Link linkEntity = linkService.findOrCreateByUrl(linkDto.url(), linkDto.lastUpdated());

        Optional<ChatLink> existingChatLink = chatLinkRepository.findByChatIdAndLinkId(chatId, linkEntity.id());
        if (existingChatLink.isPresent()) {
            throw new LinkAlreadyExistsException("Ссылка уже добавлена");
        }

        ChatLink chatLink = new ChatLink();
        ChatLinkId chatLinkId = new ChatLinkId();
        chatLinkId.chatId(chatId);
        chatLinkId.linkId(linkEntity.id());
        chatLink.id(chatLinkId);
        chatLink.chat(chat);
        chatLink.link(linkEntity);

        for (String tagName : linkDto.tags()) {
            Tag tag = tagService.findOrCreateByName(tagName);
            chatLink.tags().add(tag);

            if (chatTagRepository.findByChatIdAndTagId(chatId, tag.id()).isEmpty()) {
                ChatTag chatTag = new ChatTag();
                ChatTagId chatTagId = new ChatTagId();
                chatTagId.chatId(chatId);
                chatTagId.tagId(tag.id());
                chatTag.id(chatTagId);
                chatTag.chat(chat);
                chatTag.tag(tag);
                chatTagRepository.save(chatTag);
            }
        }

        List<Filter> filters = filterService.findOrCreateByNames(linkDto.filters());
        chatLink.filters().addAll(filters);

        chatLinkRepository.save(chatLink);

        return new LinkResponse(linkEntity.id(), linkEntity.url(), linkDto.tags(), linkDto.filters());
    }

    @Override
    @Transactional
    public LinkResponse removeLink(long chatId, String url) {
        Link link = linkService.findByUrl(url);

        ChatLink chatLink = chatLinkRepository
                .findByChatIdAndLinkId(chatId, link.id())
                .orElseThrow(() -> new LinkNotFoundException("Отсутствует ссылка для удаления"));

        chatLinkRepository.delete(chatLink);

        return new LinkResponse(link.id(), link.url(), List.of(), List.of());
    }

    @Override
    public List<Long> getChatIdsByLink(String url) {
        Link link = linkService.findByUrl(url);
        List<ChatLink> chatLinks = chatLinkRepository.findByLinkId(link.id());
        return chatLinks.stream().map(chatLink -> chatLink.chat().id()).toList();
    }
}
