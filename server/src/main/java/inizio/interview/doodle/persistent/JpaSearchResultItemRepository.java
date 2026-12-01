package inizio.interview.doodle.persistent;

import inizio.interview.doodle.domain.SearchResultItem;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

// Repository interface for managing SearchResultItem entities
// Providing method to retrieve search result items by their associated search result ID
@Repository
public interface JpaSearchResultItemRepository extends JpaRepository<SearchResultItem, Long> {
    List<SearchResultItem> findByResultId(Long resultId);
}
