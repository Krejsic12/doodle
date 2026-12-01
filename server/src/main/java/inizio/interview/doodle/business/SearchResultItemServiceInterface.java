package inizio.interview.doodle.business;

import inizio.interview.doodle.domain.SearchResultItem;

import java.util.List;

// Interface for managing search result items
public interface SearchResultItemServiceInterface {
    SearchResultItem getSearchResultItemById(Long id);

    List<SearchResultItem> getSearchResultItemsByResultId(Long resultId);
}
