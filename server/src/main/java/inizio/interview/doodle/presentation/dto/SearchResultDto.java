package inizio.interview.doodle.presentation.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.List;

// Data Transfer Object (DTO) for representing search results
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class SearchResultDto {
    private Long id;
    private String query;
    private String searchedAt;

    private List<Long> items;
}
