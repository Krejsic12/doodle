package inizio.interview.doodle.client_direct;

import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.util.UriComponentsBuilder;

import java.io.IOException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;

// Client for performing Google searches using Jsoup to fetch HTML pages as DOM objects
@Component
public class GoogleSearchClientJsoup implements DomSearchClientInterface {

    @Value("${app.google.search.url}")
    private String baseUrl;

    @Override
    public Document searchHtmlPage(String query) {
        // Build the Google search URL with the query parameter
        String url = UriComponentsBuilder
                .fromUriString(baseUrl)
                .queryParam("q", URLEncoder.encode(query, StandardCharsets.UTF_8))
                .build(true)
                .toUriString();
        
        // Use Jsoup to connect to the Google search URL and fetch the HTML page as a DOM object
        try {
            return Jsoup.connect(url).userAgent("Mozilla/5.0 (Windows NT 10.0; Win64; x64) " +
                    "AppleWebKit/537.36 (KHTML, like Gecko) " +
                    "Chrome/101.0.4951.54 Safari/537.36").get();
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }
}
