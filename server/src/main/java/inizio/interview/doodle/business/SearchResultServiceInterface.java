package inizio.interview.doodle.business;

import inizio.interview.doodle.domain.SearchResult;

import java.util.List;

// Interface for managing search results and executing searches
public interface SearchResultServiceInterface {
    SearchResult getSearchResultById(Long id);

    List<SearchResult> getLast10SearchResults();

    SearchResult executeSearch(String query);
}
