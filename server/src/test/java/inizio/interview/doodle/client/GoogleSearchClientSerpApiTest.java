package inizio.interview.doodle.client;

import com.google.gson.JsonObject;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import serpapi.SerpApi;
import serpapi.SerpApiException;

import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.anyMap;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class GoogleSearchClientSerpApiTest {

    @Mock
    private SerpApi serpApi;

    @InjectMocks
    private GoogleSearchClientSerpApi client;

    @Test
    void search_searchParametersAndResponse() throws SerpApiException {
        // Mock the SerpApi search method to return a successful response
        JsonObject response = new JsonObject();
        response.addProperty("status", "Success");
        when(serpApi.search(anyMap())).thenReturn(response);

        JsonObject result = client.search("cats");

        // Capture the parameters passed to the SerpApi search method and verify them
        ArgumentCaptor<Map<String, String>> parametersCaptor =
                ArgumentCaptor.forClass(Map.class);
        verify(serpApi).search(parametersCaptor.capture());
        assertThat(parametersCaptor.getValue())
                .containsEntry("q", "cats")
                .containsEntry("location", "Czechia")
                .containsEntry("hl", "cs")
                .containsEntry("gl", "cz")
                .containsEntry("google_domain", "google.com")
                .hasSize(5);
        // Verify that the response from the client is the same as the mocked response
        assertThat(result).isSameAs(response);
    }

    @Test
    void search_wrapsException() throws SerpApiException {
        SerpApiException exception = new SerpApiException("SerpApi unavailable");
        when(serpApi.search(anyMap())).thenThrow(exception);

        assertThatThrownBy(() -> client.search("cats"))
                .isInstanceOf(RuntimeException.class)
                .hasMessage("Error executing search query")
                .hasCause(exception);
    }
}
