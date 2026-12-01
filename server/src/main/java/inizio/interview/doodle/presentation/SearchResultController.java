package inizio.interview.doodle.presentation;

import inizio.interview.doodle.business.SearchResultServiceInterface;
import inizio.interview.doodle.domain.SearchResult;
import inizio.interview.doodle.presentation.converter.DtoConverter;
import inizio.interview.doodle.presentation.dto.SearchResultDto;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

// Controller for handling search result related requests, including retrieving search results, search history, and executing new searches.
@RestController
@RequestMapping("rest/api/search-result")
@RequiredArgsConstructor
public class SearchResultController {
    private final SearchResultServiceInterface resultService;

    private final DtoConverter<SearchResultDto, SearchResult> resultDtoConverter;

    @GetMapping(path = "{id}")
    public SearchResultDto getSearchResult(@PathVariable Long id) {
        SearchResult result = resultService.getSearchResultById(id);
        return resultDtoConverter.toDto(result);
    }

    @GetMapping(path = "history")
    public List<SearchResultDto> getSearchHistory() {
        List<SearchResult> results = resultService.getLast10SearchResults();
        return results.stream().map(resultDtoConverter::toDto).toList();
    }

    @PostMapping(path = "execute-search")
    public SearchResultDto executeSearch(@RequestBody String query) {
        SearchResult result = resultService.executeSearch(query);
        return resultDtoConverter.toDto(result);
    }
}
