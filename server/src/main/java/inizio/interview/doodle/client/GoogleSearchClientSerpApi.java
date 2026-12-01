package inizio.interview.doodle.client;

import com.google.gson.JsonObject;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import serpapi.SerpApi;
import serpapi.SerpApiException;

import java.util.HashMap;
import java.util.Map;

// Client for performing Google searches using the SerpApi
@Component
@RequiredArgsConstructor
public class GoogleSearchClientSerpApi implements SearchClientInterface {

    private final SerpApi serpApi;

    @Override
    public JsonObject search(String query) {
        // Prepare parameters for the search query (query, location, language...)
        Map<String, String> parameter = new HashMap<>();
        parameter.put("q", query);
        parameter.put("location", "Czechia");
        parameter.put("hl", "cs");
        parameter.put("gl", "cz");
        parameter.put("google_domain", "google.com");

        try {
            return serpApi.search(parameter);
        } catch (SerpApiException ex) {
            throw new RuntimeException("Error executing search query", ex);
        }
    }
}
