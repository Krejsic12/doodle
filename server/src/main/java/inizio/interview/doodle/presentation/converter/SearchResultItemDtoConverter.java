package inizio.interview.doodle.presentation.converter;

import inizio.interview.doodle.domain.SearchResultItem;
import inizio.interview.doodle.persistent.JpaSearchResultRepository;
import inizio.interview.doodle.presentation.dto.SearchResultItemDto;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

// Converter class for converting between SearchResultItem DTOs and entities
@Component
@RequiredArgsConstructor
public class SearchResultItemDtoConverter extends DtoConverter<SearchResultItemDto, SearchResultItem> {
    private final JpaSearchResultRepository resultRepo;

    @Override
    public SearchResultItemDto toDto(SearchResultItem searchResultItem) {
        return new SearchResultItemDto(
                searchResultItem.getId(),
                searchResultItem.getTitle(),
                searchResultItem.getUrl(),
                searchResultItem.getSiteName(),
                searchResultItem.getSnippet(),
                searchResultItem.getResult().getId()

        );
    }

    @Override
    public SearchResultItem toEntity(SearchResultItemDto searchResultItemDto) {
        return new SearchResultItem(
                searchResultItemDto.getId(),
                searchResultItemDto.getTitle(),
                searchResultItemDto.getUrl(),
                searchResultItemDto.getSiteName(),
                searchResultItemDto.getSnippet(),
                resultRepo.findById(searchResultItemDto.getResult())
                        .orElseThrow(() -> new EntityNotFoundException("Entity in relation not found"))
        );
    }
}
