package inizio.interview.doodle.business;

import inizio.interview.doodle.domain.SearchResultItem;
import inizio.interview.doodle.persistent.JpaSearchResultItemRepository;
import jakarta.persistence.EntityNotFoundException;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

// Service for managing search result items
@Service
@Transactional
@RequiredArgsConstructor
public class SearchResultItemService implements SearchResultItemServiceInterface {
    private final JpaSearchResultItemRepository itemRepo;

    @Override
    public SearchResultItem getSearchResultItemById(Long id) {
        return itemRepo.findById(id).orElseThrow(() ->
                new EntityNotFoundException("SearchResultItem with id " + id + " not found"));
    }

    @Override
    public List<SearchResultItem> getSearchResultItemsByResultId(Long resultId) {
        return itemRepo.findByResultId(resultId);
    }
}
