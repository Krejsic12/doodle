package inizio.interview.doodle.client_direct;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class GoogleSearchClientPlaywrightTest {

    @Test
    void isGoogleTrafficChallenge_recognizesInvalidSiteKeyDomain() {
        assertThat(GoogleSearchClientPlaywright.isGoogleTrafficChallenge(
                "<html>ERROR for site owner: Invalid domain for site key</html>"))
                .isTrue();
    }

    @Test
    void isGoogleTrafficChallenge_recognizesUnusualTrafficPage() {
        assertThat(GoogleSearchClientPlaywright.isGoogleTrafficChallenge(
                "<html>Our systems detected unusual traffic. Is it really you, not a robot?</html>"))
                .isTrue();
    }

    @Test
    void isGoogleTrafficChallenge_doesNotRejectSearchResults() {
        assertThat(GoogleSearchClientPlaywright.isGoogleTrafficChallenge(
                "<html><body>Search results</body></html>"))
                .isFalse();
    }
}
