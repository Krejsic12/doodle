package inizio.interview.doodle.client_direct;

import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.http.client.ClientHttpRequest;
import org.springframework.stereotype.Component;
import org.springframework.http.HttpMethod;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.util.UriComponentsBuilder;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.net.URI;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;

// Client for performing Google searches using RestTemplate to fetch HTML pages
@Component
@RequiredArgsConstructor
public class GoogleSearchClientRestTemplate implements FileSearchClientInterface {

    @Value("${app.google.search.url}")
    private String baseUrl;

    private final RestTemplate restTemplate;

    @Override
    public Path searchHtmlPage(String query) {
        // Build the Google search URL with the query parameter
        String url = UriComponentsBuilder
                .fromUriString(baseUrl)
                .queryParam("q", URLEncoder.encode(query, StandardCharsets.UTF_8))
                //.queryParam("hl", "cs")
                //.queryParam("gl", "cz")
                //.queryParam("num", 10)
                //.queryParam("pws", 0)
                .build(true)
                .toUriString();

        Path htmlFile;
        try {
            // Create a temporary file to store the HTML response
            htmlFile = Files.createTempFile("google-search-", ".html");
        } catch (IOException e) {
            throw new UncheckedIOException("Failed to save Google search response", e);
        }

        try {
            // Execute the GET request to the Google search URL and save the response to the temporary file
            Path downloadedFile = restTemplate.execute(URI.create(url), HttpMethod.GET, this::prepareHeaders, response -> {
                Files.copy(response.getBody(), htmlFile, StandardCopyOption.REPLACE_EXISTING);
                return htmlFile;
            });
            if (downloadedFile == null) {
                throw new IllegalStateException("Google search returned no response");
            }
            return downloadedFile;
        } catch (RuntimeException e) {
            try {
                Files.deleteIfExists(htmlFile);
            } catch (IOException cleanupException) {
                e.addSuppressed(cleanupException);
            }
            throw e;
        }
    }

    // Prepare HTTP headers for the request, including User-Agent and Accept headers
    private void prepareHeaders(ClientHttpRequest request) {
        HttpHeaders headers = request.getHeaders();


        headers.set(HttpHeaders.USER_AGENT,
                "Mozilla/5.0 (Windows NT 10.0; Win64; x64) " +
                        "AppleWebKit/537.36 (KHTML, like Gecko) " +
                        "Chrome/157.0.0.0 Safari/537.36");

        headers.set(HttpHeaders.ACCEPT,
                "text/html,application/xhtml+xml,application/xml;q=0.9," +
                        "image/avif,image/webp,*/*;q=0.8");

        headers.set(HttpHeaders.ACCEPT_LANGUAGE,
                "cs-CZ,cs;q=0.9,sk;q=0.8");

        /*
        headers.set("Sec-Fetch-Dest", "document");
        headers.set("Sec-Fetch-Mode", "navigate");
        headers.set("Sec-Fetch-Site", "same-origin");
        headers.set("Sec-Fetch-User", "?1");

        headers.set("Upgrade-Insecure-Requests", "1");

        /*
        if (cookieHeader != null && !cookieHeader.isBlank()) {
            headers.set(HttpHeaders.COOKIE, cookieHeader);
        }
        */
    }
}
