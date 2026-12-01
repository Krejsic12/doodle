package inizio.interview.doodle.client_direct;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.web.client.HttpServerErrorException;
import org.springframework.web.client.RestTemplate;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Set;
import java.util.stream.Collectors;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.requestTo;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withSuccess;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withStatus;

class GoogleSearchClientRestTemplateTest {
    private final String baseUrl = "https://www.google.com/search";

    @Test
    void searchHtmlPage_downloadsHtmlIntoTemporaryFile() throws IOException {
        // Create a RestTemplate and a MockRestServiceServer to simulate the Google search response
        RestTemplate restTemplate = new RestTemplate();
        MockRestServiceServer server = MockRestServiceServer.bindTo(restTemplate).build();
        GoogleSearchClientRestTemplate client = createClient(restTemplate, baseUrl);
        String html = "<html><body>results</body></html>";
        server.expect(requestTo(baseUrl + "?q=cats+and+dogs"))
                .andRespond(withSuccess(html, MediaType.TEXT_HTML));

        Path result = client.searchHtmlPage("cats and dogs");

        // Verify that the server received the expected request and that the result file exists and contains the expected HTML content
        try {
            server.verify();
            assertThat(result).exists();
            assertThat(result.getFileName().toString()).endsWith(".html");
            assertThat(Files.readString(result, StandardCharsets.UTF_8)).isEqualTo(html);
        } finally {
            Files.deleteIfExists(result);
        }
    }

    @ParameterizedTest
    @CsvSource({
            "'cats & dogs', 'cats+%26+dogs'",
            "'C++', 'C%2B%2B'",
            "'café', 'caf%C3%A9'",
            "'a/b?c', 'a%2Fb%3Fc'"
    })
    void searchHtmlPage_encodesQueryForUrl(String query, String encodedQuery) throws IOException {
        RestTemplate restTemplate = new RestTemplate();
        MockRestServiceServer server = MockRestServiceServer.bindTo(restTemplate).build();
        server.expect(requestTo(baseUrl + "?q=" + encodedQuery))
                .andRespond(withSuccess("<html></html>", MediaType.TEXT_HTML));
        GoogleSearchClientRestTemplate client = createClient(restTemplate, baseUrl);

        Path result = client.searchHtmlPage(query);

        try {
            server.verify();
            assertThat(result).exists();
        } finally {
            Files.deleteIfExists(result);
        }
    }

    @Test
    void searchHtmlPage_serverErrorDeletesTemporaryFile() throws IOException {
        RestTemplate restTemplate = new RestTemplate();
        MockRestServiceServer server = MockRestServiceServer.bindTo(restTemplate).build();
        server.expect(requestTo(baseUrl + "?q=cats"))
                .andRespond(withStatus(HttpStatus.BAD_GATEWAY));
        GoogleSearchClientRestTemplate client = createClient(restTemplate, baseUrl);
        // Capture the set of temporary search files before making the request
        Set<Path> filesBeforeRequest = temporarySearchFiles();

        assertThatThrownBy(() -> client.searchHtmlPage("cats"))
                .isInstanceOf(HttpServerErrorException.class);
        server.verify();
        // Verify that no new temporary search files were created after the request
        assertThat(temporarySearchFiles()).isEqualTo(filesBeforeRequest);
    }

    // Helper method to get the set of temporary search files in the system's temporary directory
    private Set<Path> temporarySearchFiles() throws IOException {
        try (var files = Files.list(Path.of(System.getProperty("java.io.tmpdir")))) {
            return files.filter(path -> path.getFileName().toString().startsWith("google-search-")
                            && path.getFileName().toString().endsWith(".html"))
                    .collect(Collectors.toSet());
        }
    }

    private GoogleSearchClientRestTemplate createClient(RestTemplate restTemplate, String baseUrl) {
        GoogleSearchClientRestTemplate client = new GoogleSearchClientRestTemplate(restTemplate);
        ReflectionTestUtils.setField(client, "baseUrl", baseUrl);
        return client;
    }
}
