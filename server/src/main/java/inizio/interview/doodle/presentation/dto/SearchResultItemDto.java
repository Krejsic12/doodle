package inizio.interview.doodle.presentation.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

// Data Transfer Object (DTO) representing a search result item
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class SearchResultItemDto {
    private Long id;
    private String title;
    private String url;
    private String siteName;
    private String snippet;

    private Long result;
}
