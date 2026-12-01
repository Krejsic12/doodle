package inizio.interview.doodle.client;

import com.google.gson.JsonObject;

// Interface for search clients
public interface SearchClientInterface {
    JsonObject search(String query);
}
