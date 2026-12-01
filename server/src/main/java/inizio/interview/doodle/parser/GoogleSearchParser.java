package inizio.interview.doodle.parser;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import inizio.interview.doodle.domain.SearchResultItem;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

// Implementation of SearchParserInterface for parsing Google search results from a JSON object into a list of SearchResultItem objects
@Component
public class GoogleSearchParser implements SearchParserInterface {

    @Override
    public List<SearchResultItem> parse(JsonObject json) {
        List<SearchResultItem> results = new ArrayList<>();

        // Check if the JSON object contains the "organic_results" key and if it is not null
        JsonElement jsonResults = json.get("organic_results");
        if (jsonResults == null || jsonResults.isJsonNull()) {
            return results;
        }

        // Iterate through each element in the "organic_results" array and extract relevant information to create SearchResultItem objects
        jsonResults.getAsJsonArray().forEach(jsonElement -> {
            SearchResultItem item = new SearchResultItem();

            JsonObject jsonItem = jsonElement.getAsJsonObject();
            item.setTitle(jsonItem.get("title").getAsString());
            item.setUrl(jsonItem.get("link").getAsString());
            item.setSiteName(getOptionalString(jsonItem, "source"));
            item.setSnippet(getOptionalString(jsonItem, "snippet"));

            results.add(item);
        });

        return results;
    }

    // Helper method to safely retrieve a string value from a JSON object, returning null if the key is not present or the value is null
    private String getOptionalString(JsonObject json, String key) {
        JsonElement value = json.get(key);
        return value == null || value.isJsonNull() ? null : value.getAsString();
    }
}
