package inizio.interview.doodle.persistent;

import inizio.interview.doodle.domain.SearchResult;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

// Repository interface for managing SearchResult entities
// Providing method to retrieve the last 10 search results ordered by the searchedAt timestamp
@Repository
public interface JpaSearchResultRepository extends JpaRepository<SearchResult, Long> {
    List<SearchResult> findTop10ByOrderBySearchedAtDesc();
}
