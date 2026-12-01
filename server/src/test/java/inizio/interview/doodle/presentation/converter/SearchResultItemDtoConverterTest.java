package inizio.interview.doodle.presentation.converter;

import inizio.interview.doodle.domain.SearchResult;
import inizio.interview.doodle.domain.SearchResultItem;
import inizio.interview.doodle.persistent.JpaSearchResultRepository;
import inizio.interview.doodle.presentation.dto.SearchResultItemDto;
import jakarta.persistence.EntityNotFoundException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class SearchResultItemDtoConverterTest {

    @Mock
    private JpaSearchResultRepository resultRepo;

    @InjectMocks
    private SearchResultItemDtoConverter converter;

    @Test
    void toDto_mapsAllFields() {
        LocalDateTime searchedAt = LocalDateTime.of(2026, 11, 29, 12, 30);
        SearchResult result = new SearchResult(10L, "query", searchedAt, null);
        SearchResultItem item = new SearchResultItem(
                20L, "title", "https://example.com", "Example", "description", result);

        SearchResultItemDto dto = converter.toDto(item);

        assertThat(dto.getId()).isEqualTo(20L);
        assertThat(dto.getTitle()).isEqualTo("title");
        assertThat(dto.getUrl()).isEqualTo("https://example.com");
        assertThat(dto.getSiteName()).isEqualTo("Example");
        assertThat(dto.getSnippet()).isEqualTo("description");
        assertThat(dto.getResult()).isEqualTo(10L);
    }

    @Test
    void toEntity_mapsAllFields() {
        LocalDateTime searchedAt = LocalDateTime.of(2026, 11, 29, 12, 30);
        SearchResult result = new SearchResult(10L, "query", searchedAt, null);
        when(resultRepo.findById(10L)).thenReturn(Optional.of(result));
        SearchResultItemDto dto = new SearchResultItemDto(
                20L, "title", "https://example.com", "Example", "description", 10L);

        SearchResultItem item = converter.toEntity(dto);

        assertThat(item.getId()).isEqualTo(20L);
        assertThat(item.getTitle()).isEqualTo("title");
        assertThat(item.getUrl()).isEqualTo("https://example.com");
        assertThat(item.getSiteName()).isEqualTo("Example");
        assertThat(item.getSnippet()).isEqualTo("description");
        assertThat(item.getResult()).isEqualTo(result);
    }

    @Test
    void toEntity_resultNotFound() {
        when(resultRepo.findById(10L)).thenReturn(Optional.empty());
        SearchResultItemDto dto = new SearchResultItemDto(
                20L, "title", "https://example.com", "Example", "description", 10L);

        assertThatThrownBy(() -> converter.toEntity(dto))
                .isInstanceOf(EntityNotFoundException.class)
                .hasMessage("Entity in relation not found");
    }
}
