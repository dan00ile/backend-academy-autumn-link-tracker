package backend.academy.scrapper.service.impl;

import backend.academy.scrapper.dto.CreateTagRequest;
import backend.academy.scrapper.dto.TagResponse;
import backend.academy.scrapper.dto.ListTagsResponse;
import backend.academy.scrapper.entity.Chat;
import backend.academy.scrapper.entity.ChatLink;
import backend.academy.scrapper.entity.ChatLinkId;
import backend.academy.scrapper.entity.ChatTag;
import backend.academy.scrapper.entity.Tag;
import backend.academy.scrapper.exception.ChatLinkNotFoundException;
import backend.academy.scrapper.exception.ChatNotFoundException;
import backend.academy.scrapper.exception.TagAlreadyExistsException;
import backend.academy.scrapper.exception.TagNotFoundException;
import backend.academy.scrapper.repository.impl.orm.ChatLinkRepository;
import backend.academy.scrapper.repository.impl.orm.ChatRepository;
import backend.academy.scrapper.repository.impl.orm.ChatTagRepository;
import backend.academy.scrapper.repository.impl.orm.TagRepository;
import backend.academy.scrapper.service.TagService;
import lombok.RequiredArgsConstructor;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@RequiredArgsConstructor
public class OrmTagService implements TagService {
    private final TagRepository tagRepository;
    private final ChatRepository chatRepository;
    private final ChatLinkRepository chatLinkRepository;
    private final ChatTagRepository chatTagRepository;

    @Override
    @Transactional
    public TagResponse createTag(CreateTagRequest request) {
        tagRepository.findByName(request.name())
                .ifPresent(tag -> {
                    throw new TagAlreadyExistsException("Тег с именем " + request.name() + " уже существует");
                });

        Tag tag = new Tag();
        tag.name(request.name());
        tag = tagRepository.save(tag);

        return mapTagToResponse(tag);
    }

    @Override
    public TagResponse getTagById(Long id) {
        Tag tag = tagRepository.findById(id)
                .orElseThrow(() -> new TagNotFoundException("Тег с ID " + id + " не найден"));
        return mapTagToResponse(tag);
    }

    @Override
    public TagResponse getTagByName(String name) {
        Tag tag = tagRepository.findByName(name)
                .orElseThrow(() -> new TagNotFoundException("Тег с именем " + name + " не найден"));
        return mapTagToResponse(tag);
    }

    @Override
    public ListTagsResponse getAllTags() {
        List<Tag> tags = tagRepository.findAll();
        List<TagResponse> tagResponses = tags.stream()
                .map(this::mapTagToResponse)
                .collect(Collectors.toList());
        return new ListTagsResponse(tagResponses, tagResponses.size());
    }

    @Override
    @Transactional
    public void deleteTag(Long id) {
        Tag tag = tagRepository.findById(id)
                .orElseThrow(() -> new TagNotFoundException("Тег с ID " + id + " не найден"));

        tagRepository.delete(tag);
    }

    @Override
    @Transactional
    public TagResponse createTagForChat(Long chatId, CreateTagRequest request) {
        Chat chat = chatRepository.findById(chatId)
                .orElseThrow(() -> new ChatNotFoundException("Чат с ID " + chatId + " не найден"));

        Tag tag;
        try {
            tag = tagRepository.findByName(request.name())
                    .orElseThrow(() -> new TagNotFoundException(""));
        } catch (TagNotFoundException e) {
            tag = new Tag();
            tag.name(request.name());
            tag = tagRepository.save(tag);
        }

        if (chatTagRepository.findByChatIdAndTagId(chatId, tag.id()).isEmpty()) {
            ChatTag chatTag = new ChatTag();
            chatTag.chat(chat);
            chatTag.tag(tag);
            chatTagRepository.save(chatTag);
        }

        return mapTagToResponse(tag);
    }

    @Override
    public List<TagResponse> getTagsByChat(Long chatId) {
        if (chatRepository.findById(chatId).isEmpty()) {
            throw new ChatNotFoundException("Чат с ID " + chatId + " не найден");
        }

        List<ChatTag> chatTags = chatTagRepository.findByChatId(chatId);

        return chatTags.stream()
                .map(chatTag -> mapTagToResponse(chatTag.tag()))
                .collect(Collectors.toList());
    }

    @Override
    @Transactional
    public void addTagToChat(Long chatId, Long tagId) {
        Chat chat = chatRepository.findById(chatId)
                .orElseThrow(() -> new ChatNotFoundException("Чат с ID " + chatId + " не найден"));

        Tag tag = tagRepository.findById(tagId)
                .orElseThrow(() -> new TagNotFoundException("Тег с ID " + tagId + " не найден"));

        // Проверяем, есть ли уже такой тег у чата
        if (chatTagRepository.findByChatIdAndTagId(chatId, tagId).isEmpty()) {
            // Создаем связь между чатом и тегом
            ChatTag chatTag = new ChatTag();
            chatTag.chat(chat);
            chatTag.tag(tag);
            chatTagRepository.save(chatTag);
        }
    }

    @Override
    @Transactional
    public void removeTagFromChat(Long chatId, Long tagId) {
        if (chatRepository.findById(chatId).isEmpty()) {
            throw new ChatNotFoundException("Чат с ID " + chatId + " не найден");
        }

        if (tagRepository.findById(tagId).isEmpty()) {
            throw new TagNotFoundException("Тег с ID " + tagId + " не найден");
        }

        chatTagRepository.deleteByChatIdAndTagId(chatId, tagId);

        chatLinkRepository.findByChatId(chatId).forEach(chatLink -> {
            chatLink.tags().removeIf(tag -> tag.id().equals(tagId));
            chatLinkRepository.save(chatLink);
        });
    }

    @Override
    public List<TagResponse> getTagsByLinkId(Long linkId, Long chatId) {
        ChatLinkId chatLinkId = new ChatLinkId();
        chatLinkId.chatId(chatId);
        chatLinkId.linkId(linkId);

        ChatLink chatLink = chatLinkRepository.findById(chatLinkId)
                .orElseThrow(() -> new ChatLinkNotFoundException("Связь между чатом и ссылкой не найдена"));

        return chatLink.tags().stream()
                .map(this::mapTagToResponse)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional
    public void addTagToLink(Long chatId, Long linkId, Long tagId) {
        ChatLinkId chatLinkId = new ChatLinkId();
        chatLinkId.chatId(chatId);
        chatLinkId.linkId(linkId);

        ChatLink chatLink = chatLinkRepository.findById(chatLinkId)
                .orElseThrow(() -> new ChatLinkNotFoundException("Связь между чатом и ссылкой не найдена"));

        Tag tag = tagRepository.findById(tagId)
                .orElseThrow(() -> new TagNotFoundException("Тег с ID " + tagId + " не найден"));

        if (chatTagRepository.findByChatIdAndTagId(chatId, tagId).isEmpty()) {
            Chat chat = chatRepository.findById(chatId)
                    .orElseThrow(() -> new ChatNotFoundException("Чат с ID " + chatId + " не найден"));

            ChatTag chatTag = new ChatTag();
            chatTag.chat(chat);
            chatTag.tag(tag);
            chatTagRepository.save(chatTag);
        }

        chatLink.tags().add(tag);
        chatLinkRepository.save(chatLink);
    }

    @Override
    @Transactional
    public void removeTagFromLink(Long chatId, Long linkId, Long tagId) {
        ChatLinkId chatLinkId = new ChatLinkId();
        chatLinkId.chatId(chatId);
        chatLinkId.linkId(linkId);

        ChatLink chatLink = chatLinkRepository.findById(chatLinkId)
                .orElseThrow(() -> new ChatLinkNotFoundException("Связь между чатом и ссылкой не найдена"));

        Tag tag = tagRepository.findById(tagId)
                .orElseThrow(() -> new TagNotFoundException("Тег с ID " + tagId + " не найден"));

        chatLink.tags().remove(tag);
        chatLinkRepository.save(chatLink);
    }

    @Override
    public List<TagResponse> getAvailableTagsForLink(Long chatId, Long linkId) {
        ChatLinkId chatLinkId = new ChatLinkId();
        chatLinkId.chatId(chatId);
        chatLinkId.linkId(linkId);

        ChatLink chatLink = chatLinkRepository.findById(chatLinkId)
                .orElseThrow(() -> new ChatLinkNotFoundException("Связь между чатом и ссылкой не найдена"));

        List<Tag> chatTags = chatTagRepository.findByChatId(chatId)
                .stream()
                .map(ChatTag::tag)
                .toList();

        return chatTags.stream()
                .filter(tag -> !chatLink.tags().contains(tag))
                .map(this::mapTagToResponse)
                .collect(Collectors.toList());
    }

    private TagResponse mapTagToResponse(Tag tag) {
        return new TagResponse(tag.id(), tag.name());
    }

    @Override
    @Transactional
    public Tag findOrCreateByName(String name) {
        return tagRepository.findByName(name)
            .orElseGet(() -> {
                Tag newTag = new Tag();
                newTag.name(name);
                return tagRepository.save(newTag);
            });
    }
}
