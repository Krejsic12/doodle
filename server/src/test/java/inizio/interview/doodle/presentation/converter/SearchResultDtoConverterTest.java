package inizio.interview.doodle.presentation.converter;

import inizio.interview.doodle.domain.SearchResult;
import inizio.interview.doodle.domain.SearchResultItem;
import inizio.interview.doodle.persistent.JpaSearchResultItemRepository;
import inizio.interview.doodle.presentation.dto.SearchResultDto;
import jakarta.persistence.EntityNotFoundException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.AssertionsForClassTypes.assertThatThrownBy;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class SearchResultDtoConverterTest {

    @Mock
    private JpaSearchResultItemRepository itemRepo;

    @InjectMocks
    private SearchResultDtoConverter converter;

    @Test
    void toDto_mapsAllFields() {
        LocalDateTime searchedAt = LocalDateTime.of(2026, 11, 29, 12, 30);
        SearchResultItem item1 = new SearchResultItem(20L, "title1", "https://example1.com", "Example1", "description", null);
        SearchResultItem item2 = new SearchResultItem(21L, "title2", "https://example2.com", "Example2", "description", null);
        SearchResult result = new SearchResult(10L, "query", searchedAt, List.of(item1, item2));

        SearchResultDto dto = converter.toDto(result);

        assertThat(dto.getId()).isEqualTo(10L);
        assertThat(dto.getQuery()).isEqualTo("query");
        assertThat(dto.getSearchedAt()).isEqualTo(searchedAt.toString());
        assertThat(dto.getItems()).containsExactly(20L, 21L);
    }

    @Test
    void toDto_EmptyRelation() {
        LocalDateTime searchedAt = LocalDateTime.of(2026, 11, 29, 12, 30);
        SearchResult result = new SearchResult(10L, "query", searchedAt, List.of());

        SearchResultDto dto = converter.toDto(result);

        assertThat(dto.getItems()).isEmpty();
    }

    @Test
    void toEntity_mapsAllFields() {
        LocalDateTime searchedAt = LocalDateTime.of(2026, 11, 29, 12, 30);
        SearchResultItem item1 = new SearchResultItem(20L, "title1", "https://example1.com", "Example1", "description", null);
        SearchResultItem item2 = new SearchResultItem(21L, "title2", "https://example2.com", "Example2", "description", null);
        when(itemRepo.findById(20L)).thenReturn(Optional.of(item1));
        when(itemRepo.findById(21L)).thenReturn(Optional.of(item2));
        SearchResultDto dto = new SearchResultDto(10L, "query", searchedAt.toString(), List.of(20L, 21L));

        SearchResult result = converter.toEntity(dto);

        assertThat(result.getId()).isEqualTo(10L);
        assertThat(result.getQuery()).isEqualTo("query");
        assertThat(result.getSearchedAt()).isEqualTo(searchedAt);
        assertThat(result.getItems()).containsExactly(item1, item2);
    }

    @Test
    void toEntity_emptyRelation() {
        SearchResultDto dto = new SearchResultDto(10L, "query", "2026-11-29T12:30:00", null);

        SearchResult result = converter.toEntity(dto);

        assertThat(result.getItems()).isEmpty();
        verifyNoInteractions(itemRepo);
    }

    @Test
    void toEntity_itemNotFound() {
        when(itemRepo.findById(20L)).thenReturn(Optional.empty());
        SearchResultDto dto = new SearchResultDto(10L, "query", "2026-11-29T12:30:00", List.of(20L));

        assertThatThrownBy(() -> converter.toEntity(dto))
                .isInstanceOf(EntityNotFoundException.class)
                .hasMessageContaining("Entity in relation not found");
    }
}
