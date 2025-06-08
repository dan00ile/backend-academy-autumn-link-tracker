package backend.academy.scrapper.service.impl;

import backend.academy.scrapper.dto.CreateTagRequest;
import backend.academy.scrapper.dto.ListTagsResponse;
import backend.academy.scrapper.dto.TagDTO;
import backend.academy.scrapper.dto.TagResponse;
import backend.academy.scrapper.exception.ChatLinkNotFoundException;
import backend.academy.scrapper.exception.ChatNotFoundException;
import backend.academy.scrapper.exception.TagNotFoundException;
import backend.academy.scrapper.repository.impl.SqlTagRepository;
import backend.academy.scrapper.service.TagService;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.transaction.annotation.Transactional;

@RequiredArgsConstructor
public class SqlTagService implements TagService {
    private final SqlTagRepository tagRepository;

    @Override
    @Transactional
    public TagResponse createTag(CreateTagRequest request) {
        TagDTO tag = tagRepository.createTag(request.name());
        return new TagResponse(tag.id(), tag.name());
    }

    @Override
    public TagResponse getTagById(Long id) {
        TagDTO tag = tagRepository
                .getTagById(id)
                .orElseThrow(() -> new TagNotFoundException("Тег с ID " + id + " не найден"));
        return new TagResponse(tag.id(), tag.name());
    }

    @Override
    public TagResponse getTagByName(String name) {
        TagDTO tag = tagRepository
                .getTagByName(name)
                .orElseThrow(() -> new TagNotFoundException("Тег с именем " + name + " не найден"));
        return new TagResponse(tag.id(), tag.name());
    }

    @Override
    public ListTagsResponse getAllTags() {
        List<TagDTO> tags = tagRepository.getAllTags();
        List<TagResponse> responses =
                tags.stream().map(tag -> new TagResponse(tag.id(), tag.name())).toList();
        return new ListTagsResponse(responses, responses.size());
    }

    @Override
    @Transactional
    public void deleteTag(Long id) {
        if (tagRepository.tagNotExist(id)) {
            throw new TagNotFoundException("Тег с ID " + id + " не найден");
        }
        tagRepository.deleteTag(id);
    }

    @Override
    @Transactional
    public TagResponse createTagForChat(Long chatId, CreateTagRequest request) {
        if (tagRepository.chatNotExist(chatId)) {
            throw new ChatNotFoundException("Чат с ID " + chatId + " не найден");
        }
        TagDTO tag =
                tagRepository.getTagByName(request.name()).orElseGet(() -> tagRepository.createTag(request.name()));
        tagRepository.addTagToChat(chatId, tag.id());
        return new TagResponse(tag.id(), tag.name());
    }

    @Override
    public List<TagResponse> getTagsByChat(Long chatId) {
        if (tagRepository.chatNotExist(chatId)) {
            throw new ChatNotFoundException("Чат с ID " + chatId + " не найден");
        }
        return tagRepository.getTagsForChat(chatId).stream()
                .map(tag -> new TagResponse(tag.id(), tag.name()))
                .toList();
    }

    @Override
    @Transactional
    public void addTagToChat(Long chatId, Long tagId) {
        if (tagRepository.chatNotExist(chatId)) {
            throw new ChatNotFoundException("Чат с ID " + chatId + " не найден");
        }
        if (tagRepository.tagNotExist(tagId)) {
            throw new TagNotFoundException("Тег с ID " + tagId + " не найден");
        }
        tagRepository.addTagToChat(chatId, tagId);
    }

    @Override
    @Transactional
    public void removeTagFromChat(Long chatId, Long tagId) {
        if (tagRepository.chatNotExist(chatId)) {
            throw new ChatNotFoundException("Чат с ID " + chatId + " не найден");
        }
        if (tagRepository.tagNotExist(tagId)) {
            throw new TagNotFoundException("Тег с ID " + tagId + " не найден");
        }
        boolean removed = tagRepository.removeTagFromChat(chatId, tagId);
        if (removed) {
            tagRepository.removeTagFromChatLinks(chatId, tagId);
        }
    }

    @Override
    public List<TagResponse> getTagsByLinkId(Long linkId, Long chatId) {
        if (tagRepository.chatLinkNotExist(chatId, linkId)) {
            throw new ChatLinkNotFoundException("Связь между чатом и ссылкой не найдена");
        }
        return tagRepository.getTagsForLink(chatId, linkId).stream()
                .map(tag -> new TagResponse(tag.id(), tag.name()))
                .toList();
    }

    @Override
    @Transactional
    public void addTagToLink(Long chatId, Long linkId, Long tagId) {
        if (tagRepository.chatLinkNotExist(chatId, linkId)) {
            throw new ChatLinkNotFoundException("Связь между чатом и ссылкой не найдена");
        }
        if (tagRepository.tagNotExist(tagId)) {
            throw new TagNotFoundException("Тег с ID " + tagId + " не найден");
        }
        if (tagRepository.getTagsForChat(chatId).stream()
                .noneMatch(tag -> tag.id().equals(tagId))) {
            tagRepository.addTagToChat(chatId, tagId);
        }
        tagRepository.addTagToLink(chatId, linkId, tagId);
    }

    @Override
    @Transactional
    public void removeTagFromLink(Long chatId, Long linkId, Long tagId) {
        if (tagRepository.chatLinkNotExist(chatId, linkId)) {
            throw new ChatLinkNotFoundException("Связь между чатом и ссылкой не найдена");
        }
        if (tagRepository.tagNotExist(tagId)) {
            throw new TagNotFoundException("Тег с ID " + tagId + " не найден");
        }
        tagRepository.removeTagFromLink(chatId, linkId, tagId);
    }

    @Override
    public List<TagResponse> getAvailableTagsForLink(Long chatId, Long linkId) {
        if (tagRepository.chatLinkNotExist(chatId, linkId)) {
            throw new ChatLinkNotFoundException("Связь между чатом и ссылкой не найдена");
        }
        return tagRepository.getAvailableTagsForLink(chatId, linkId).stream()
                .map(tag -> new TagResponse(tag.id(), tag.name()))
                .toList();
    }

    @Override
    @Transactional
    public backend.academy.scrapper.entity.Tag findOrCreateByName(String name) {
        TagDTO tagDto = tagRepository.getTagByName(name).orElseGet(() -> tagRepository.createTag(name));

        backend.academy.scrapper.entity.Tag tag = new backend.academy.scrapper.entity.Tag();
        tag.id(tagDto.id());
        tag.name(tagDto.name());
        return tag;
    }
}
