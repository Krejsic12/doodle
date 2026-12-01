package inizio.interview.doodle.presentation.converter;

import inizio.interview.doodle.domain.SearchResult;
import inizio.interview.doodle.domain.SearchResultItem;
import inizio.interview.doodle.persistent.JpaSearchResultItemRepository;
import inizio.interview.doodle.presentation.dto.SearchResultDto;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;

// Converter class for converting between SearchResult DTOs and entities
@Component
@RequiredArgsConstructor
public class SearchResultDtoConverter extends DtoConverter<SearchResultDto, SearchResult> {
    private final JpaSearchResultItemRepository itemRepo;

    @Override
    public SearchResultDto toDto(SearchResult searchResult) {
        return new SearchResultDto(
                searchResult.getId(),
                searchResult.getQuery(),
                searchResult.getSearchedAt().toString(),
                searchResult.getItems().stream().map(SearchResultItem::getId).toList()
        );
    }

    @Override
    public SearchResult toEntity(SearchResultDto searchResultDto) {
        // Parse the searchedAt field from the DTO, defaulting to the current time if it's null
        LocalDateTime searchedAt = searchResultDto.getSearchedAt() != null
                ? LocalDateTime.parse(searchResultDto.getSearchedAt())
                : LocalDateTime.now();

        return new SearchResult(
                searchResultDto.getId(),
                searchResultDto.getQuery(),
                searchedAt,
                getEntities(searchResultDto.getItems(), itemRepo::findById)
        );
    }
}
