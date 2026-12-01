package inizio.interview.doodle.domain;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;
import java.util.List;

// Entity representing a search result, which contains the search query, timestamp, and associated search result items
@Entity
@Table(name = "result")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class SearchResult {
    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    @Column(name = "id_result", nullable = false)
    private Long id;
    @Column(name = "query", nullable = false)
    private String query;
    @Column(name = "searched_at", nullable = false)
    private LocalDateTime searchedAt;

    @OneToMany(targetEntity = SearchResultItem.class, mappedBy = "result",
            fetch = FetchType.LAZY, orphanRemoval = true)
    private List<SearchResultItem> items;
}
