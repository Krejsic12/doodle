package inizio.interview.doodle.business;

import com.google.gson.JsonObject;
import inizio.interview.doodle.client.SearchClientInterface;
import inizio.interview.doodle.domain.SearchResult;
import inizio.interview.doodle.domain.SearchResultItem;
import inizio.interview.doodle.parser.SearchParserInterface;
import inizio.interview.doodle.persistent.JpaSearchResultItemRepository;
import inizio.interview.doodle.persistent.JpaSearchResultRepository;
import jakarta.persistence.EntityNotFoundException;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class SearchResultServiceTest {

    private final JpaSearchResultRepository resultRepo = mock(JpaSearchResultRepository.class);
    private final JpaSearchResultItemRepository itemRepo = mock(JpaSearchResultItemRepository.class);
    private final SearchClientInterface searchClient = mock(SearchClientInterface.class);
    private final SearchParserInterface searchParser = mock(SearchParserInterface.class);
    private final SearchResultService service =
            new SearchResultService(resultRepo, itemRepo, searchClient, searchParser);

    @Test
    void getSearchResultById_returnsStoredResult() {
        SearchResult result = new SearchResult();
        result.setId(42L);
        when(resultRepo.findById(42L)).thenReturn(Optional.of(result));

        assertThat(service.getSearchResultById(42L)).isSameAs(result);
    }

    @Test
    void getSearchResultById_throwsWhenMissing() {
        when(resultRepo.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.getSearchResultById(99L))
                .isInstanceOf(EntityNotFoundException.class)
                .hasMessage("Result with id 99 not found");
    }

    @Test
    void getLast10SearchResults_returnsMostRecentResults() {
        List<SearchResult> results = List.of(new SearchResult(), new SearchResult());
        when(resultRepo.findTop10ByOrderBySearchedAtDesc()).thenReturn(results);

        assertThat(service.getLast10SearchResults()).isSameAs(results);
    }

    @Test
    void executeSearch_savesResultAndAssociatesParsedItems() {
        JsonObject json = new JsonObject();
        json.addProperty("status", "Success");
        SearchResultItem first = new SearchResultItem();
        SearchResultItem second = new SearchResultItem();
        when(searchClient.search("cats")).thenReturn(json);
        when(searchParser.parse(json)).thenReturn(List.of(first, second));
        // Mock the save method to assign an ID to the saved SearchResult
        when(resultRepo.save(any(SearchResult.class))).thenAnswer(invocation -> {
            SearchResult saved = invocation.getArgument(0);
            saved.setId(123L);
            return saved;
        });
        LocalDateTime before = LocalDateTime.now();

        SearchResult result = service.executeSearch("cats");

        LocalDateTime after = LocalDateTime.now();
        // Capture the SearchResult that was saved to the repository and verify its properties
        ArgumentCaptor<SearchResult> resultCaptor = ArgumentCaptor.forClass(SearchResult.class);
        verify(resultRepo).save(resultCaptor.capture());
        SearchResult savedResult = resultCaptor.getValue();
        assertThat(savedResult).isSameAs(result);
        assertThat(savedResult.getId()).isEqualTo(123L);
        assertThat(savedResult.getQuery()).isEqualTo("cats");
        // Verify that the searchedAt timestamp is within the expected range
        assertThat(savedResult.getSearchedAt()).isBetween(before, after);
        assertThat(savedResult.getItems()).containsExactly(first, second);
        // Verify that the items were saved and associated with the SearchResult
        assertThat(first.getResult()).isSameAs(savedResult);
        assertThat(second.getResult()).isSameAs(savedResult);
        verify(itemRepo).save(first);
        verify(itemRepo).save(second);
    }
}
