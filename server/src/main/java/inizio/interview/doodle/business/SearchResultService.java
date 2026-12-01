package inizio.interview.doodle.business;

import com.google.gson.JsonObject;
import inizio.interview.doodle.client.SearchClientInterface;
import inizio.interview.doodle.domain.SearchResult;
import inizio.interview.doodle.domain.SearchResultItem;
import inizio.interview.doodle.parser.SearchParserInterface;
import inizio.interview.doodle.persistent.JpaSearchResultItemRepository;
import inizio.interview.doodle.persistent.JpaSearchResultRepository;
import jakarta.persistence.EntityNotFoundException;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

// Service for managing search results and executing searches
@Service
@Transactional
@RequiredArgsConstructor
public class SearchResultService implements SearchResultServiceInterface{
    private final JpaSearchResultRepository resultRepo;
    private final JpaSearchResultItemRepository itemRepo;

    private final SearchClientInterface searchClient;

    private final SearchParserInterface searchParser;

    @Override
    public SearchResult getSearchResultById(Long id) {
        return resultRepo.findById(id).orElseThrow(() ->
                new EntityNotFoundException("Result with id " + id + " not found"));
    }

    @Override
    public List<SearchResult> getLast10SearchResults() {
        return resultRepo.findTop10ByOrderBySearchedAtDesc();
    }

    @Override
    public SearchResult executeSearch(String query) {
        JsonObject json = searchClient.search(query);

        List<SearchResultItem> items = searchParser.parse(json);

        // Create a new SearchResult and save it to the repository, get the generated ID
        SearchResult result = new SearchResult(
                null,
                query,
                LocalDateTime.now(),
                new ArrayList<>()
        );
        result.setId(resultRepo.save(result).getId());

        // Associate each SearchResultItem with the SearchResult and save them to the repository
        items.forEach(item -> {
            item.setResult(result);
            result.getItems().add(item);
            itemRepo.save(item);
        });

        return result;
    }
}
