package inizio.interview.doodle.persistent;

import inizio.interview.doodle.domain.SearchResult;
import inizio.interview.doodle.domain.SearchResultItem;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;

import java.time.LocalDateTime;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest(properties = {
        "spring.datasource.url=jdbc:h2:mem:search-result-items",
        "spring.datasource.driver-class-name=org.h2.Driver",
        "spring.jpa.database-platform=org.hibernate.dialect.H2Dialect",
        "spring.jpa.hibernate.ddl-auto=create-drop"
})
class JpaSearchResultItemRepositoryTest {

    @Autowired
    private JpaSearchResultRepository searchResultRepository;

    @Autowired
    private JpaSearchResultItemRepository itemRepository;

    @Test
    void findByResultId_findsItemsOfTheResult() {
        SearchResult result = searchResultRepository.save(
                new SearchResult(null, "find some amazing items", LocalDateTime.now(), List.of()));
        SearchResult otherResult = searchResultRepository.save(
                new SearchResult(null, "find some other items", LocalDateTime.now(), List.of()));
        itemRepository.save(new SearchResultItem(null, "item-1", "https://example1.com", null, null, result));
        itemRepository.save(new SearchResultItem(null, "item-2", "https://example2.com", null, null, result));
        itemRepository.save(new SearchResultItem(null, "item-3", "https://example3.com", null, null, otherResult));

        List<SearchResultItem> items = itemRepository.findByResultId(result.getId());

        assertThat(items).hasSize(2).extracting(SearchResultItem::getTitle)
                .containsExactlyInAnyOrder("item-1", "item-2");
    }
}
