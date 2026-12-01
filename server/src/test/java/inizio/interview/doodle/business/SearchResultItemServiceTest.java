package inizio.interview.doodle.business;

import inizio.interview.doodle.domain.SearchResultItem;
import inizio.interview.doodle.persistent.JpaSearchResultItemRepository;
import jakarta.persistence.EntityNotFoundException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class SearchResultItemServiceTest {

    @Mock
    private JpaSearchResultItemRepository itemRepo;

    @InjectMocks
    private SearchResultItemService service;

    @Test
    void getSearchResultItemById_returnsStoredItem() {
        SearchResultItem item = new SearchResultItem();
        item.setId(7L);
        when(itemRepo.findById(7L)).thenReturn(Optional.of(item));

        assertThat(service.getSearchResultItemById(7L)).isSameAs(item);
    }

    @Test
    void getSearchResultItemById_throwsWhenMissing() {
        when(itemRepo.findById(8L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.getSearchResultItemById(8L))
                .isInstanceOf(EntityNotFoundException.class)
                .hasMessage("SearchResultItem with id 8 not found");
    }

    @Test
    void getSearchResultItemsByResultId_returnsMatchingItems() {
        SearchResultItem first = new SearchResultItem();
        SearchResultItem second = new SearchResultItem();
        List<SearchResultItem> items = List.of(first, second);
        when(itemRepo.findByResultId(15L)).thenReturn(items);

        assertThat(service.getSearchResultItemsByResultId(15L)).isSameAs(items);
    }
}
