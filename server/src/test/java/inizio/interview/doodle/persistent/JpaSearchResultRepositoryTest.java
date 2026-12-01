package inizio.interview.doodle.persistent;

import inizio.interview.doodle.domain.SearchResult;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest(properties = {
        "spring.datasource.url=jdbc:h2:mem:search-results",
        "spring.datasource.driver-class-name=org.h2.Driver",
        "spring.jpa.database-platform=org.hibernate.dialect.H2Dialect",
        "spring.jpa.hibernate.ddl-auto=create-drop"
})
class JpaSearchResultRepositoryTest {

    @Autowired
    private JpaSearchResultRepository repository;

    @Test
    void findTop10ByOrderBySearchedAtDesc_findsLast10() {
        LocalDateTime start = LocalDateTime.of(2026, 1, 1, 0, 0);
        List<SearchResult> results = new ArrayList<>();
        // Create 11 search results with different timestamps
        for (int i = 0; i < 11; i++) {
            results.add(new SearchResult(null, "search-" + i, start.plusMinutes(i), List.of()));
        }
        repository.saveAll(results);

        List<SearchResult> recentResults = repository.findTop10ByOrderBySearchedAtDesc();

        assertThat(recentResults).hasSize(10);
        assertThat(recentResults.get(0).getSearchedAt()).isEqualTo(start.plusMinutes(10));
        assertThat(recentResults.get(9).getSearchedAt()).isEqualTo(start.plusMinutes(1));
    }
}
