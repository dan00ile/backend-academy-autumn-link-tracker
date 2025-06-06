package backend.academy.scrapper.service;

import backend.academy.scrapper.dto.CreateTagRequest;
import backend.academy.scrapper.dto.TagResponse;
import backend.academy.scrapper.dto.ListTagsResponse;
import backend.academy.scrapper.entity.Tag;
import java.util.List;

public interface TagService {
    TagResponse createTag(CreateTagRequest request);
    
    TagResponse getTagById(Long id);
    
    TagResponse getTagByName(String name);
    
    ListTagsResponse getAllTags();
    
    void deleteTag(Long id);
    
    TagResponse createTagForChat(Long chatId, CreateTagRequest request);
    
    List<TagResponse> getTagsByChat(Long chatId);
    
    void addTagToChat(Long chatId, Long tagId);
    
    void removeTagFromChat(Long chatId, Long tagId);
    
    List<TagResponse> getTagsByLinkId(Long linkId, Long chatId);
    
    void addTagToLink(Long chatId, Long linkId, Long tagId);
    
    void removeTagFromLink(Long chatId, Long linkId, Long tagId);
    
    List<TagResponse> getAvailableTagsForLink(Long chatId, Long linkId);
    
    Tag findOrCreateByName(String name);
} 