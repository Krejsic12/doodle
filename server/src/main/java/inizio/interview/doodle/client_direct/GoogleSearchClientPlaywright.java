package inizio.interview.doodle.client_direct;

import com.microsoft.playwright.Browser;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.Playwright;
import com.microsoft.playwright.options.WaitUntilState;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Primary;
import org.springframework.stereotype.Component;
import org.springframework.web.util.UriComponentsBuilder;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

// Client for performing Google searches using Playwright (browser automation) to fetch HTML pages
@Component
@Primary
public class GoogleSearchClientPlaywright implements FileSearchClientInterface {

    @Value("${app.google.search.url}")
    private String baseUrl;

    @Override
    public Path searchHtmlPage(String query) {
        // Build the Google search URL with the query parameter
        String url = UriComponentsBuilder
                .fromUriString(baseUrl)
                .queryParam("q", URLEncoder.encode(query, StandardCharsets.UTF_8))
                .build(true)
                .toUriString();

        Path htmlFile;
        try {
            // Create a temporary file to store the HTML response
            htmlFile = Files.createTempFile("google-search-", ".html");
        } catch (IOException e) {
            throw new UncheckedIOException("Failed to save Google search response", e);
        }

        // Use Playwright to launch a headless browser, navigate to the Google search URL, and save the HTML content to the temporary file
        try (Playwright playwright = Playwright.create()) {
            try (Browser browser = playwright.chromium().launch()) {
                Page page = browser.newPage();
                page.navigate(url, new Page.NavigateOptions().setWaitUntil(WaitUntilState.DOMCONTENTLOADED));
                String html = page.content();
                // Check if Google returned an automated-traffic challenge instead of search results
                if (isGoogleTrafficChallenge(html)) {
                    throw new IllegalStateException(
                            "Google returned an automated-traffic challenge instead of search results.");
                }
                Files.writeString(htmlFile, html);
            }
            return htmlFile;
        } catch (IOException | RuntimeException e) {
            try {
                Files.deleteIfExists(htmlFile);
            } catch (IOException cleanupException) {
                e.addSuppressed(cleanupException);
            }
            throw new RuntimeException("Failed to retrieve Google search results", e);
        }
    }

    // Identifies if the HTML contains an automated-traffic challenge instead of search results
    static boolean isGoogleTrafficChallenge(String html) {
        String normalizedHtml = html.toLowerCase(java.util.Locale.ROOT);
        return normalizedHtml.contains("invalid domain for site key")
                || (normalizedHtml.contains("unusual traffic")
                && normalizedHtml.contains("not a robot"));
    }
}
