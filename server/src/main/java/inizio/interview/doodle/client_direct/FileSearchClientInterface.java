package inizio.interview.doodle.client_direct;

import java.nio.file.Path;

// NOT USED
// Interface for search clients that return HTML pages as files
public interface FileSearchClientInterface {
    Path searchHtmlPage(String query);
}
