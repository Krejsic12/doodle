package inizio.interview.doodle.domain;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

// Entity representing a search result item, which contains the title, URL, site name, snippet, and associated search result
@Entity
@Table(name = "item")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class SearchResultItem {
    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    @Column(name = "id_item", nullable = false)
    private Long id;
    @Column(name = "title", nullable = false)
    private String title;
    @Column(name = "url", nullable = false)
    private String url;
    @Column(name = "site_name", nullable = true)
    private String siteName;
    @Column(name = "snippet", nullable = true)
    private String snippet;

    @ManyToOne(fetch = FetchType.LAZY, targetEntity = SearchResult.class)
    @JoinColumn(name = "id_result", nullable = false)
    private SearchResult result;
}
