package inizio.interview.doodle.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import serpapi.SerpApi;

import java.util.HashMap;
import java.util.Map;

// Configuration class for SerpApi client setup
@Configuration
public class SerpApiConfig {

    @Value("${app.serpapi.api.key}")
    private String apiKey;

    @Bean
    public SerpApi serpApi() {
        // Set up authentication parameters for SerpApi client
        Map<String, String> auth = new HashMap<>();
        auth.put("api_key", apiKey);
        auth.put("engine", "google");

        return new SerpApi(auth);
    }
}
