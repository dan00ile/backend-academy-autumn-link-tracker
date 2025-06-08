package backend.academy.scrapper.repository;

import backend.academy.scrapper.ScrapperTestConfiguration;
import backend.academy.scrapper.entity.Tag;
import backend.academy.scrapper.repository.impl.orm.TagRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.context.annotation.Import;
import org.testcontainers.junit.jupiter.Testcontainers;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
@Testcontainers
@Import(ScrapperTestConfiguration.class)
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
class JpaTagRepositoryTest {
    @Autowired
    private TagRepository tagRepository;

    @Test
    void shouldSaveTag() {
        Tag tag = Tag.builder()
                .name("java")
                .build();


        Tag savedTag = tagRepository.save(tag);

        assertThat(savedTag.id()).isNotNull();
        assertThat(savedTag.name()).isEqualTo("java");
    }

    @Test
    void shouldFindTagByName() {

        String tagName = "spring";
        Tag tag = Tag.builder()
                .name(tagName)
                .build();
        tagRepository.save(tag);


        Optional<Tag> foundTag = tagRepository.findByName(tagName);


        assertThat(foundTag).isPresent();
        assertThat(foundTag.get().name()).isEqualTo(tagName);
    }

    @Test
    void shouldReturnEmptyWhenTagNotFound() {

        Optional<Tag> notFoundTag = tagRepository.findByName("nonexistent-tag");


        assertThat(notFoundTag).isEmpty();
    }

    @Test
    void shouldFindAllTags() {
        tagRepository.deleteAll();

        Tag tag1 = Tag.builder().name("java").build();
        Tag tag2 = Tag.builder().name("spring").build();
        Tag tag3 = Tag.builder().name("docker").build();

        tagRepository.saveAll(List.of(tag1, tag2, tag3));


        List<Tag> allTags = tagRepository.findAll();


        assertThat(allTags).hasSize(3);
        assertThat(allTags).extracting(Tag::name)
                .containsExactlyInAnyOrder("java", "spring", "docker");
    }

    @Test
    void shouldUpdateTag() {

        Tag tag = Tag.builder()
                .name("old-name")
                .build();
        Tag savedTag = tagRepository.save(tag);


        savedTag.name("new-name");
        Tag updatedTag = tagRepository.save(savedTag);


        assertThat(updatedTag.name()).isEqualTo("new-name");

        Optional<Tag> retrievedTag = tagRepository.findById(updatedTag.id());
        assertThat(retrievedTag).isPresent();
        assertThat(retrievedTag.get().name()).isEqualTo("new-name");
    }

    @Test
    void shouldDeleteTag() {

        Tag tag = Tag.builder()
                .name("to-delete")
                .build();
        Tag savedTag = tagRepository.save(tag);


        tagRepository.delete(savedTag);
        Optional<Tag> foundTag = tagRepository.findById(savedTag.id());


        assertThat(foundTag).isEmpty();
    }
}
