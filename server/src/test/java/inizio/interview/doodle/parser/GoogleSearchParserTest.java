package inizio.interview.doodle.parser;

import com.google.gson.JsonParser;
import inizio.interview.doodle.domain.SearchResultItem;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class GoogleSearchParserTest {

    private final GoogleSearchParser parser = new GoogleSearchParser();

    @Test
    void parse_multipleItems() {
        var json = JsonParser.parseString("""
                {
                  "organic_results": [
                    {
                      "title": "First result",
                      "link": "https://example1.com/first",
                      "source": "Example",
                      "snippet": "First description",
                      "something_else": "This should be ignored"
                    },
                    {
                      "title": "Second result",
                      "link": "https://example2.org/second",
                      "source": "Example Org",
                      "snippet": "Second description"
                    }
                  ]
                }
                """).getAsJsonObject();

        List<SearchResultItem> results = parser.parse(json);

        assertThat(results).hasSize(2);
        assertThat(results).extracting(SearchResultItem::getTitle)
                .containsExactly("First result", "Second result");
        assertThat(results).extracting(SearchResultItem::getUrl)
                .containsExactly("https://example1.com/first", "https://example2.org/second");
        assertThat(results).extracting(SearchResultItem::getSiteName)
                .containsExactly("Example", "Example Org");
        assertThat(results).extracting(SearchResultItem::getSnippet)
                .containsExactly("First description", "Second description");
        assertThat(results).allSatisfy(item -> {
            assertThat(item.getId()).isNull();
            assertThat(item.getResult()).isNull();
        });
    }

    @Test
    void parse_noItems() {
        var json = JsonParser.parseString("""
                {"organic_results": []}
                """).getAsJsonObject();

        assertThat(parser.parse(json)).isEmpty();
    }

    @Test
    void parse_missingOrganicResults() {
        var json = JsonParser.parseString("{\"other results\": []}").getAsJsonObject();

        assertThat(parser.parse(json)).isEmpty();
    }

    @Test
    void parse_missingOptionalAttributes() {
        var json = JsonParser.parseString("""
                {
                  "organic_results": [
                    {
                      "title": "Result without optional metadata",
                      "link": "https://example.com"
                    }
                  ]
                }
                """).getAsJsonObject();

        List<SearchResultItem> results = parser.parse(json);

        assertThat(results).hasSize(1);
        assertThat(results.get(0).getTitle()).isEqualTo("Result without optional metadata");
        assertThat(results.get(0).getUrl()).isEqualTo("https://example.com");
        assertThat(results.get(0).getSiteName()).isNull();
        assertThat(results.get(0).getSnippet()).isNull();
    }
}
