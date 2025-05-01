package backend.academy.scrapper.dto;

import lombok.AllArgsConstructor;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
public class TagDTO {
    @EqualsAndHashCode.Include
    private Long id;
    
    private String name;
} 