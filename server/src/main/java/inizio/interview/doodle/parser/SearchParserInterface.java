package inizio.interview.doodle.parser;

import com.google.gson.JsonObject;
import inizio.interview.doodle.domain.SearchResultItem;

import java.util.List;

// Interface for parsing search results from a JSON object into a list of SearchResultItem objects
public interface SearchParserInterface {
    List<SearchResultItem> parse(JsonObject json);
}
